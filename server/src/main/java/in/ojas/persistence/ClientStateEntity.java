package in.ojas.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "client_states")
public class ClientStateEntity {

    @Id
    private UUID userId;

    @Column(nullable = false)
    private String questionnaireVersion;

    @Lob
    @Column(nullable = false)
    private String answersJson = "{}";

    @Lob
    private String prakritiJson;

    @Lob
    private String lifestyleJson;

    @Lob
    private String dietJson;

    @Lob
    private String inbodyJson;

    @Lob
    private String workoutJson;

    @Lob
    private String combinedJson;

    public ClientStateEntity() {
    }

    public ClientStateEntity(UUID userId, String questionnaireVersion) {
        this.userId = userId;
        this.questionnaireVersion = questionnaireVersion;
        this.answersJson = "{}";
    }

    public UUID getUserId() {
        return userId;
    }

    public String getQuestionnaireVersion() {
        return questionnaireVersion;
    }

    public void setQuestionnaireVersion(String questionnaireVersion) {
        this.questionnaireVersion = questionnaireVersion;
    }

    public String getAnswersJson() {
        return answersJson;
    }

    public void setAnswersJson(String answersJson) {
        this.answersJson = answersJson;
    }

    public String getPrakritiJson() {
        return prakritiJson;
    }

    public void setPrakritiJson(String prakritiJson) {
        this.prakritiJson = prakritiJson;
    }

    public String getLifestyleJson() {
        return lifestyleJson;
    }

    public void setLifestyleJson(String lifestyleJson) {
        this.lifestyleJson = lifestyleJson;
    }

    public String getDietJson() {
        return dietJson;
    }

    public void setDietJson(String dietJson) {
        this.dietJson = dietJson;
    }

    public String getInbodyJson() {
        return inbodyJson;
    }

    public void setInbodyJson(String inbodyJson) {
        this.inbodyJson = inbodyJson;
    }

    public String getWorkoutJson() {
        return workoutJson;
    }

    public void setWorkoutJson(String workoutJson) {
        this.workoutJson = workoutJson;
    }

    public String getCombinedJson() {
        return combinedJson;
    }

    public void setCombinedJson(String combinedJson) {
        this.combinedJson = combinedJson;
    }
}
