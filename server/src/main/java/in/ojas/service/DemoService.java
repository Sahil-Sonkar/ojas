package in.ojas.service;

import in.ojas.api.dto.AuthResponse;
import in.ojas.domain.inbody.InBodyMetrics;
import in.ojas.domain.inbody.InBodyParser;
import in.ojas.domain.inbody.InBodyReport;
import in.ojas.persistence.UserEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DemoService {

    public static final String SAMPLE_INBODY = """
            InBody270
            Height 172 cm
            Weight 78.4 kg
            Skeletal Muscle Mass 31.2 kg
            Percent Body Fat 28.6
            Body Fat Mass 22.4 kg
            BMI 26.5
            Total Body Water 41.8 kg
            Visceral Fat Level 10
            BMR 1584
            InBody Score 72
            """;

    private final ClientService clients;
    private final InBodyParser parser;

    public DemoService(ClientService clients, InBodyParser parser) {
        this.clients = clients;
        this.parser = parser;
    }

    @Transactional
    public AuthResponse loadDemo() {
        AuthResponse created = clients.createSession("Demo");
        UserEntity user = clients.userByToken(created.token());
        InBodyReport inbody = parser.fromMetrics(new InBodyMetrics(
                78.4, 172.0, 26.5, 28.6, 31.2, 22.4, 41.8, 10.0, 1584.0, 72.0
        ), "sample-inbody.txt");
        clients.applySnapshot(user, "Demo", demoAnswers(), inbody);
        return new AuthResponse(created.token(), clients.snapshot(user));
    }

    private static Map<String, String> demoAnswers() {
        Map<String, String> answers = new LinkedHashMap<>();
        answers.put("frame", "medium");
        answers.put("weight", "easy_gain");
        answers.put("skin", "warm");
        answers.put("hair", "fine");
        answers.put("eyes", "sharp");
        answers.put("nails", "pink");
        answers.put("lips", "red");
        answers.put("teeth", "sensitive");
        answers.put("joints", "loose");
        answers.put("gait", "purposeful");
        answers.put("heat", "hate_sun");
        answers.put("sweat", "profuse");
        answers.put("thirst", "keen");
        answers.put("agni", "tikshna");
        answers.put("digestion", "hot");
        answers.put("kostha", "mridu");
        answers.put("sleep", "moderate");
        answers.put("stamina", "intense");
        answers.put("voice", "clear");
        answers.put("speech", "precise");
        answers.put("stress", "irritable");
        answers.put("memory", "sharp");
        answers.put("focus", "driven");
        answers.put("dreams", "fire");
        answers.put("rasa", "sweet_bitter_cold");
        answers.put("friendship", "loyal_intense");
        answers.put("wake", "regular");
        answers.put("meals", "irregular");
        answers.put("work", "desk");
        answers.put("activity", "low");
        answers.put("diet_type", "vegetarian");
        answers.put("cuisine", "north");
        answers.put("cooking", "simple");
        answers.put("allergies", "");
        answers.put("injuries", "tight lower back");
        return answers;
    }
}
