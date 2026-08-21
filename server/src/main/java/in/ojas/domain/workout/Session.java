package in.ojas.domain.workout;

import java.util.List;

public record Session(
        int weekday,
        String title,
        int durationMin,
        String intensity,
        String timeOfDay,
        String modality,
        List<String> blocks,
        String cue
) {
    public Session withDuration(int minutes) {
        return new Session(weekday, title, minutes, intensity, timeOfDay, modality, blocks, cue);
    }
}
