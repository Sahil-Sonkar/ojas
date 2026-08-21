package in.ojas.domain;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Dosha {
    vata,
    pitta,
    kapha;

    @JsonValue
    public String json() {
        return name();
    }
}
