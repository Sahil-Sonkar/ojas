package in.ojas.domain.inbody;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record InBodyReport(
        String sourceName,
        String rawText,
        InBodyMetrics metrics,
        double confidence,
        String status
) {
    public static final double CONFIDENCE_THRESHOLD = 0.5;

    public boolean parsed() {
        return "parsed".equals(status);
    }
}
