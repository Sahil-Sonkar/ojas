package in.ojas.domain.inbody;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record InBodyMetrics(
        double weightKg,
        Double heightCm,
        Double bmi,
        double pbf,
        double smmKg,
        Double bfmKg,
        Double tbwKg,
        Double visceralFat,
        Double bmrKcal,
        Double inbodyScore
) {
    public InBodyMetrics withBmi(Double computed) {
        return new InBodyMetrics(weightKg, heightCm, computed, pbf, smmKg, bfmKg, tbwKg, visceralFat, bmrKcal, inbodyScore);
    }
}
