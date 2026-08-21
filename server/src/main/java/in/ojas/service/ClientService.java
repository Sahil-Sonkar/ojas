package in.ojas.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.ojas.api.ApiException;
import in.ojas.api.dto.AuthResponse;
import in.ojas.api.dto.ClientSnapshot;
import in.ojas.domain.LifestyleExtractor;
import in.ojas.domain.LifestyleProfile;
import in.ojas.domain.PrakritiResult;
import in.ojas.domain.PrakritiScorer;
import in.ojas.domain.diet.DietEngine;
import in.ojas.domain.diet.DietPlan;
import in.ojas.domain.inbody.InBodyMetrics;
import in.ojas.domain.inbody.InBodyParser;
import in.ojas.domain.inbody.InBodyReport;
import in.ojas.domain.plan.CombinedPlan;
import in.ojas.domain.plan.PlanComposer;
import in.ojas.domain.questionnaire.QuestionnaireLoader;
import in.ojas.domain.workout.WorkoutEngine;
import in.ojas.domain.workout.WorkoutPlan;
import in.ojas.persistence.ClientStateEntity;
import in.ojas.persistence.ClientStateRepository;
import in.ojas.persistence.UserEntity;
import in.ojas.persistence.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class ClientService {

    private final UserRepository users;
    private final ClientStateRepository states;
    private final QuestionnaireLoader questionnaire;
    private final PrakritiScorer scorer;
    private final LifestyleExtractor lifestyleExtractor;
    private final DietEngine dietEngine;
    private final InBodyParser inBodyParser;
    private final WorkoutEngine workoutEngine;
    private final PlanComposer planComposer;
    private final ObjectMapper json;

    public ClientService(
            UserRepository users,
            ClientStateRepository states,
            QuestionnaireLoader questionnaire,
            PrakritiScorer scorer,
            LifestyleExtractor lifestyleExtractor,
            DietEngine dietEngine,
            InBodyParser inBodyParser,
            WorkoutEngine workoutEngine,
            PlanComposer planComposer,
            ObjectMapper json
    ) {
        this.users = users;
        this.states = states;
        this.questionnaire = questionnaire;
        this.scorer = scorer;
        this.lifestyleExtractor = lifestyleExtractor;
        this.dietEngine = dietEngine;
        this.inBodyParser = inBodyParser;
        this.workoutEngine = workoutEngine;
        this.planComposer = planComposer;
        this.json = json;
    }

    public UserEntity userByToken(String token) {
        return users.findByToken(token).orElseThrow(ApiException::unauthorized);
    }

    @Transactional
    public AuthResponse createSession(String name) {
        UserEntity user = new UserEntity(
                UUID.randomUUID(),
                name == null ? "" : name.trim(),
                UUID.randomUUID().toString(),
                Instant.now()
        );
        users.save(user);
        ClientStateEntity state = new ClientStateEntity(user.getId(), questionnaire.catalog().version());
        states.save(state);
        return new AuthResponse(user.getToken(), snapshot(user, state));
    }

    @Transactional
    public ClientSnapshot rename(UserEntity user, String name) {
        user.setName(name == null ? "" : name.trim());
        users.save(user);
        return snapshot(user);
    }

    @Transactional
    public ClientSnapshot saveAnswers(UserEntity user, Map<String, String> incoming) {
        ClientStateEntity state = stateOf(user);
        Map<String, String> answers = answersOf(state);
        if (incoming != null) {
            answers.putAll(incoming);
        }
        state.setAnswersJson(write(answers));
        state.setPrakritiJson(null);
        state.setLifestyleJson(null);
        state.setDietJson(null);
        state.setWorkoutJson(null);
        state.setCombinedJson(null);
        states.save(state);
        return snapshot(user, state);
    }

    @Transactional
    public ClientSnapshot submitAssessment(UserEntity user) {
        ClientStateEntity state = stateOf(user);
        Map<String, String> answers = answersOf(state);
        scorer.requireComplete(answers);
        PrakritiResult prakriti = scorer.score(answers);
        LifestyleProfile lifestyle = lifestyleExtractor.extract(answers);
        DietPlan diet = dietEngine.generate(prakriti, lifestyle);
        state.setPrakritiJson(write(prakriti));
        state.setLifestyleJson(write(lifestyle));
        state.setDietJson(write(diet));
        InBodyReport inbody = read(state.getInbodyJson(), InBodyReport.class);
        if (inbody != null && inbody.parsed()) {
            WorkoutPlan workout = workoutEngine.generate(prakriti, inbody.metrics(), lifestyle);
            state.setWorkoutJson(write(workout));
            state.setCombinedJson(write(planComposer.compose(prakriti, diet, workout)));
        } else {
            state.setWorkoutJson(null);
            state.setCombinedJson(null);
        }
        states.save(state);
        return snapshot(user, state);
    }

    public InBodyReport parseInBody(String text, String sourceName) {
        return inBodyParser.parseText(text, sourceName == null || sourceName.isBlank() ? "pasted-report" : sourceName);
    }

    @Transactional
    public ClientSnapshot saveInBody(UserEntity user, String sourceName, String rawText, InBodyMetrics metrics) {
        InBodyReport report;
        String source = sourceName == null || sourceName.isBlank() ? "manual" : sourceName;
        if (rawText != null && !rawText.isBlank() && metrics == null) {
            report = inBodyParser.parseText(rawText, source);
        } else if (metrics != null) {
            report = inBodyParser.fromMetrics(metrics, source);
        } else {
            throw ApiException.badRequest("Provide InBody metrics or report text.");
        }
        ClientStateEntity state = stateOf(user);
        state.setInbodyJson(write(report));
        PrakritiResult prakriti = read(state.getPrakritiJson(), PrakritiResult.class);
        LifestyleProfile lifestyle = read(state.getLifestyleJson(), LifestyleProfile.class);
        DietPlan diet = read(state.getDietJson(), DietPlan.class);
        if (!report.parsed()) {
            state.setWorkoutJson(null);
            state.setCombinedJson(null);
            states.save(state);
            throw ApiException.badRequest("We could not read enough InBody metrics. Fill weight, percent body fat, and skeletal muscle mass.");
        }
        if (prakriti == null || lifestyle == null) {
            state.setWorkoutJson(null);
            state.setCombinedJson(null);
            states.save(state);
            throw ApiException.badRequest("Confirm prakriti first.");
        }
        WorkoutPlan workout = workoutEngine.generate(prakriti, report.metrics(), lifestyle);
        state.setWorkoutJson(write(workout));
        if (diet != null) {
            state.setCombinedJson(write(planComposer.compose(prakriti, diet, workout)));
        }
        states.save(state);
        return snapshot(user, state);
    }

    @Transactional(readOnly = true)
    public ClientSnapshot snapshot(UserEntity user) {
        return snapshot(user, stateOf(user));
    }

    public ClientSnapshot snapshot(UserEntity user, ClientStateEntity state) {
        Map<String, String> answers = answersOf(state);
        PrakritiResult prakriti = read(state.getPrakritiJson(), PrakritiResult.class);
        LifestyleProfile lifestyle = read(state.getLifestyleJson(), LifestyleProfile.class);
        DietPlan diet = read(state.getDietJson(), DietPlan.class);
        InBodyReport inbody = read(state.getInbodyJson(), InBodyReport.class);
        WorkoutPlan workout = read(state.getWorkoutJson(), WorkoutPlan.class);
        CombinedPlan combined = read(state.getCombinedJson(), CombinedPlan.class);
        return new ClientSnapshot(
                user.getName(),
                state.getQuestionnaireVersion(),
                answers,
                prakriti,
                lifestyle,
                diet,
                inbody,
                workout,
                combined,
                deriveState(answers, prakriti, diet, inbody, workout, combined)
        );
    }

    @Transactional
    public void applySnapshot(UserEntity user, String name, Map<String, String> answers, InBodyReport inbody) {
        if (name != null) {
            user.setName(name);
            users.save(user);
        }
        ClientStateEntity state = stateOf(user);
        state.setAnswersJson(write(answers));
        state.setInbodyJson(inbody == null ? null : write(inbody));
        states.save(state);
        submitAssessment(user);
    }

    private ClientStateEntity stateOf(UserEntity user) {
        return states.findById(user.getId())
                .orElseGet(() -> states.save(new ClientStateEntity(user.getId(), questionnaire.catalog().version())));
    }

    private Map<String, String> answersOf(ClientStateEntity state) {
        Map<String, String> answers = read(state.getAnswersJson(), new TypeReference<>() {});
        return answers == null ? new HashMap<>() : new HashMap<>(answers);
    }

    private String write(Object value) {
        try {
            return json.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private <T> T read(String raw, Class<T> type) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return json.readValue(raw, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private <T> T read(String raw, TypeReference<T> type) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return json.readValue(raw, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    static String deriveState(
            Map<String, String> answers,
            PrakritiResult prakriti,
            DietPlan diet,
            InBodyReport inbody,
            WorkoutPlan workout,
            CombinedPlan combined
    ) {
        if (combined != null && workout != null && diet != null) {
            return "plan_active";
        }
        if (inbody != null && inbody.parsed() && workout != null) {
            return "inbody_parsed";
        }
        if (diet != null && prakriti != null) {
            return "diet_ready";
        }
        if (prakriti != null) {
            return "prakriti_confirmed";
        }
        if (answers != null && !answers.isEmpty()) {
            return "assessing";
        }
        return "registered";
    }
}
