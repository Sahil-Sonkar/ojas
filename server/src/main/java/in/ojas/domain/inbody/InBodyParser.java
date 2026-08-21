package in.ojas.domain.inbody;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class InBodyParser {

    private static final Pattern WEIGHT = Pattern.compile("(?:body\\s*)?weight[^\\d]{0,12}(\\d{2,3}(?:\\.\\d)?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern BMI = Pattern.compile("\\bBMI[^\\d]{0,12}(\\d{2}(?:\\.\\d)?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern PBF = Pattern.compile("(?:percent(?:age)?\\s*body\\s*fat|\\bPBF\\b)[^\\d]{0,12}(\\d{1,2}(?:\\.\\d)?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern SMM = Pattern.compile("(?:skeletal\\s*muscle\\s*mass|\\bSMM\\b)[^\\d]{0,12}(\\d{2}(?:\\.\\d)?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern BFM = Pattern.compile("(?:body\\s*fat\\s*mass|\\bBFM\\b)[^\\d]{0,12}(\\d{1,2}(?:\\.\\d)?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern TBW = Pattern.compile("(?:total\\s*body\\s*water|\\bTBW\\b)[^\\d]{0,12}(\\d{2}(?:\\.\\d)?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern VISCERAL = Pattern.compile("(?:visceral\\s*fat(?:\\s*level)?)[^\\d]{0,12}(\\d{1,2})", Pattern.CASE_INSENSITIVE);
    private static final Pattern BMR = Pattern.compile("(?:basal\\s*metabolic\\s*rate|\\bBMR\\b)[^\\d]{0,12}(\\d{3,4})", Pattern.CASE_INSENSITIVE);
    private static final Pattern SCORE = Pattern.compile("(?:inbody\\s*score)[^\\d]{0,12}(\\d{2,3})", Pattern.CASE_INSENSITIVE);
    private static final Pattern HEIGHT = Pattern.compile("height[^\\d]{0,12}(\\d{3}(?:\\.\\d)?)", Pattern.CASE_INSENSITIVE);

    public InBodyReport parseText(String text, String sourceName) {
        Double weight = num(text, WEIGHT);
        Double pbf = num(text, PBF);
        Double smm = num(text, SMM);
        Double height = num(text, HEIGHT);
        Double bmi = num(text, BMI);
        if (weight != null && height != null && bmi == null) {
            bmi = computeBmi(weight, height);
        }
        InBodyMetrics metrics = new InBodyMetrics(
                n(weight),
                height,
                bmi,
                n(pbf),
                n(smm),
                num(text, BFM),
                num(text, TBW),
                num(text, VISCERAL),
                num(text, BMR),
                num(text, SCORE)
        );
        int required = count(weight, pbf, smm);
        int extras = count(bmi, metrics.bfmKg(), metrics.bmrKcal(), metrics.visceralFat());
        double confidence = Math.min(1, required / 3.0 * 0.75 + extras / 4.0 * 0.25);
        confidence = Math.round(confidence * 100.0) / 100.0;
        boolean complete = required == 3;
        String status = complete && confidence >= InBodyReport.CONFIDENCE_THRESHOLD ? "parsed" : "needs_review";
        String clipped = text == null ? null : text.substring(0, Math.min(4000, text.length()));
        return new InBodyReport(sourceName, clipped, metrics, confidence, status);
    }

    public InBodyReport fromMetrics(InBodyMetrics metrics, String sourceName) {
        InBodyMetrics resolved = metrics;
        if (metrics.heightCm() != null && metrics.heightCm() > 0 && metrics.weightKg() > 0
                && (metrics.bmi() == null || metrics.bmi() == 0)) {
            resolved = metrics.withBmi(computeBmi(metrics.weightKg(), metrics.heightCm()));
        }
        boolean filled = resolved.weightKg() > 0 && resolved.pbf() > 0 && resolved.smmKg() > 0;
        return new InBodyReport(sourceName, null, resolved, filled ? 1 : 0.3, filled ? "parsed" : "needs_review");
    }

    public static double computeBmi(double weightKg, double heightCm) {
        double meters = heightCm / 100.0;
        return Math.round((weightKg / (meters * meters)) * 10.0) / 10.0;
    }

    private static Double num(String text, Pattern pattern) {
        if (text == null) {
            return null;
        }
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) {
            return null;
        }
        try {
            return Double.parseDouble(matcher.group(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static double n(Double value) {
        return value == null ? 0 : value;
    }

    private static int count(Double... values) {
        int n = 0;
        for (Double value : values) {
            if (value != null) {
                n++;
            }
        }
        return n;
    }
}
