package in.ojas.api.dto;

import in.ojas.domain.inbody.InBodyMetrics;

public record InBodyRequest(
        String sourceName,
        String rawText,
        InBodyMetrics metrics
) {
}
