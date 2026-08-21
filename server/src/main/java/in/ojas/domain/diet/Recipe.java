package in.ojas.domain.diet;

import java.util.List;

record Recipe(String name, List<String> items, String note) {
    Recipe(String name, List<String> items) {
        this(name, items, null);
    }
}
