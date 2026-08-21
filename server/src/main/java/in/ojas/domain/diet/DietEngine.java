package in.ojas.domain.diet;

import in.ojas.domain.Dosha;
import in.ojas.domain.LifestyleProfile;
import in.ojas.domain.PrakritiResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class DietEngine {

    public DietPlan generate(PrakritiResult prakriti, LifestyleProfile lifestyle) {
        Dosha main = prakriti.dominant();
        Dosha second = prakriti.secondary();
        Map<String, String> times = mealTimes(lifestyle.wake(), main);
        Recipe breakfast = scrub(simplify(pick(breakfasts(main), 0), lifestyle.cooking()), lifestyle.allergies());
        Recipe lunch = scrub(simplify(pick(lunches(main), 0), lifestyle.cooking()), lifestyle.allergies());
        Recipe snack = scrub(snacks(main), lifestyle.allergies());
        String protein = protein(lifestyle.dietType(), main);
        String lunchNote = joinNotes(lunch.note(), "Protein: " + protein);

        List<Meal> typical = new ArrayList<>();
        addMeal(typical, "breakfast", times.get("breakfast"), breakfast);
        addMeal(typical, "morning_snack", times.get("morning_snack"), snack);
        addMeal(typical, "lunch", times.get("lunch"), new Recipe(lunch.name(), lunch.items(), lunchNote));
        addMeal(typical, "evening_snack", times.get("evening_snack"), snack);
        addMeal(typical, "dinner", times.get("dinner"),
                scrub(simplify(pick(dinners(main), 0), lifestyle.cooking()), lifestyle.allergies()));

        List<DinnerEntry> weekDinners = new ArrayList<>();
        for (int weekday = 0; weekday < 7; weekday++) {
            List<Recipe> source = second != null && weekday % 2 == 1 ? dinners(second) : dinners(main);
            Recipe recipe = scrub(simplify(pick(source, weekday), lifestyle.cooking()), lifestyle.allergies());
            String dinnerTime = times.get("dinner") != null ? times.get("dinner") : "19:30";
            weekDinners.add(new DinnerEntry(weekday, new Meal("dinner", dinnerTime, recipe.name(), recipe.items(), recipe.note())));
        }

        List<String> notes = new ArrayList<>();
        if (prakriti.sama()) {
            notes.add("Sama prakṛti: keep meals regular and seasonal rather than aggressively vāta-, pitta-, or kapha-pacifying.");
        } else if (second != null) {
            notes.add("Dvandva prakṛti: dinners alternate " + prakriti.label() + " so the secondary doṣa is not ignored.");
        } else {
            notes.add("Meals follow " + prakriti.label() + " — "
                    + (main == Dosha.vata ? "warm and regular" : main == Dosha.pitta ? "cooling and punctual" : "light and spiced")
                    + ".");
        }
        notes.add(switch (lifestyle.mealRegularity()) {
            case "skipped" -> "You skip meals today. The chart still holds breakfast and lunch as non-negotiable.";
            case "irregular" -> "Anchor lunch at the listed time even when work slips. Snacks exist so you do not arrive at dinner ravenous.";
            default -> "Keep the listed windows ±20 minutes.";
        });
        notes.add(switch (lifestyle.cuisine()) {
            case "south" -> "Lean on rice, sambar, rasam, and poriyal; keep spice mild if Pitta is high.";
            case "north" -> "Lean on roti, dal, sabzi; prefer phulka over stuffed paratha.";
            default -> "Use whichever grain you already cook — rice, roti, or millet.";
        });
        if ("desk".equals(lifestyle.work())) {
            notes.add("Stand or walk 5 minutes after lunch before sitting again.");
        }
        notes.add(switch (lifestyle.agni()) {
            case "visama" -> "Viṣamāgni: keep meal times fixed; warm, cooked food; ginger before meals. Do not graze.";
            case "tikshna" -> "Tīkṣṇāgni: never skip lunch; cooling, not chilli. Acidity means the meal was late or too sharp.";
            default -> "Mandāgni: lighter plates, spices that kindle (ginger, pepper), no extra ghee. Walk after lunch.";
        });
        notes.add(switch (lifestyle.kostha()) {
            case "krura" -> "Krūra koṣṭha: ghee, warm water, and cooked greens matter more than fibre biscuits.";
            case "mridu" -> "Mṛdu koṣṭha: go easy on purgatives, tamarind, and leftover chilli.";
            default -> "Madhyama koṣṭha: keep the current bowel rhythm; do not chase cleanses.";
        });

        List<String> favor = second != null ? union(favor(main), favor(second).subList(0, Math.min(3, favor(second).size()))) : favor(main);
        List<String> avoid = second != null ? union(avoid(main), avoid(second).subList(0, Math.min(2, avoid(second).size()))) : avoid(main);

        String principle = switch (main) {
            case vata -> "Warm, moist, regular meals. Do not let more than four hours pass without food.";
            case pitta -> "Cooling, moderate spice, never skip lunch. Biggest meal at midday.";
            case kapha -> "Light, warm-spiced, smaller dinner. Skip the extra ghee and the second helping.";
        };
        String hydration = switch (main) {
            case pitta -> "Room-temperature water through the day; coconut water after heat. Avoid ice.";
            case vata -> "Warm water or ginger water. Sip, do not gulp cold bottles.";
            case kapha -> "Warm ginger or cumin water. Keep volume up; avoid sweet drinks.";
        };

        return new DietPlan(principle, times, typical, weekDinners, favor, avoid, hydration, notes);
    }

    private static void addMeal(List<Meal> meals, String slot, String time, Recipe recipe) {
        if (time == null || time.isBlank()) {
            return;
        }
        meals.add(new Meal(slot, time, recipe.name(), recipe.items(), recipe.note()));
    }

    private static Map<String, String> mealTimes(String wake, Dosha dominant) {
        Map<String, String> base = new LinkedHashMap<>();
        if ("early".equals(wake)) {
            putTimes(base, "07:00", "10:00", "12:00", "16:00", "18:30");
        } else if ("late".equals(wake)) {
            putTimes(base, "09:30", "11:30", "14:00", "17:30", "20:30");
        } else {
            putTimes(base, "08:00", "10:30", "13:00", "16:30", "19:30");
        }
        if (dominant == Dosha.kapha) {
            base.put("dinner", shift(base.get("dinner"), -30));
            base.put("morning_snack", null);
        }
        if (dominant == Dosha.vata) {
            base.put("dinner", shift(base.get("dinner"), -15));
        }
        return base;
    }

    private static void putTimes(Map<String, String> base, String breakfast, String snack, String lunch, String evening, String dinner) {
        base.put("breakfast", breakfast);
        base.put("morning_snack", snack);
        base.put("lunch", lunch);
        base.put("evening_snack", evening);
        base.put("dinner", dinner);
    }

    private static String shift(String hhmm, int minutes) {
        String[] parts = hhmm.split(":");
        int total = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]) + minutes;
        int wrapped = Math.max(6 * 60, Math.min(21 * 60, total));
        return String.format("%02d:%02d", wrapped / 60, wrapped % 60);
    }

    private static Recipe pick(List<Recipe> list, int index) {
        return list.get(index % list.size());
    }

    private static Recipe simplify(Recipe recipe, String cooking) {
        if ("elaborate".equals(cooking)) {
            return recipe;
        }
        if ("simple".equals(cooking)) {
            return new Recipe(recipe.name(), recipe.items().subList(0, Math.min(3, recipe.items().size())), recipe.note());
        }
        return new Recipe(
                "Simple: " + recipe.name(),
                recipe.items().subList(0, Math.min(2, recipe.items().size())),
                "Use leftovers or a one-pan version if needed."
        );
    }

    private static boolean containsAllergy(String text, List<String> allergies) {
        String lower = text.toLowerCase();
        return allergies.stream().anyMatch(token -> token.length() > 1 && lower.contains(token.toLowerCase()));
    }

    private static Recipe scrub(Recipe recipe, List<String> allergies) {
        if (allergies == null || allergies.isEmpty()) {
            return recipe;
        }
        List<String> items = recipe.items().stream().filter(item -> !containsAllergy(item, allergies)).toList();
        if (!containsAllergy(recipe.name(), allergies) && !items.isEmpty()) {
            return new Recipe(recipe.name(), items, recipe.note());
        }
        return new Recipe(
                "Neutral plate",
                List.of("Steamed rice or millet", "Moong dal", "Seasonal cooked vegetable"),
                "Swapped because of a listed allergy or avoid."
        );
    }

    private static String joinNotes(String left, String right) {
        if (left == null || left.isBlank()) {
            return right;
        }
        return left + " " + right;
    }

    private static List<String> union(List<String> primary, List<String> secondary) {
        Set<String> set = new LinkedHashSet<>(primary);
        set.addAll(secondary);
        return List.copyOf(set);
    }

    private static List<String> favor(Dosha dosha) {
        return switch (dosha) {
            case vata -> List.of("Warm cooked grains", "Ghee", "Soups and stews", "Sweet ripe fruit", "Root vegetables", "Rice and oats", "Warm milk if tolerated");
            case pitta -> List.of("Coconut", "Cilantro and mint", "Cucumber", "Bitter greens", "Sweet lassi", "Rice", "Ripe sweet fruit", "Ghee in moderation");
            case kapha -> List.of("Ginger and black pepper", "Leafy greens", "Millets and barley", "Legumes", "Apples and pomegranate", "Light broths", "Honey (not heated)");
        };
    }

    private static List<String> avoid(Dosha dosha) {
        return switch (dosha) {
            case vata -> List.of("Cold drinks", "Raw salads at night", "Dry snacks as a meal", "Irregular meal times", "Excess caffeine");
            case pitta -> List.of("Chilli heat", "Deep fried food", "Vinegar-heavy pickles", "Alcohol", "Skipped meals", "Sour curd at night");
            case kapha -> List.of("Heavy dairy", "Sweets and desserts", "Daytime naps after meals", "Cold desserts", "Refined flour", "Late heavy dinners");
        };
    }

    private static Recipe snacks(Dosha dosha) {
        return switch (dosha) {
            case vata -> new Recipe("Warm snack", List.of("Handful of soaked nuts or a banana", "Ginger tea"));
            case pitta -> new Recipe("Cooling snack", List.of("Coconut water or sweet fruit", "A few soaked raisins"));
            case kapha -> new Recipe("Light snack", List.of("Apple or roasted chana", "Ginger tea, no sugar"));
        };
    }

    private static String protein(String dietType, Dosha dosha) {
        return switch (dietType) {
            case "eggetarian" -> switch (dosha) {
                case vata -> "Soft scrambled eggs with ghee";
                case pitta -> "Boiled eggs, not fried, with cooling salad";
                case kapha -> "Egg-white omelette with pepper and greens";
            };
            case "nonveg" -> switch (dosha) {
                case vata -> "Slow-cooked chicken stew or fish in a mild gravy";
                case pitta -> "Grilled fish or chicken, coconut-based, low chilli";
                case kapha -> "Grilled fish or chicken, dry spices, skip cream";
            };
            default -> switch (dosha) {
                case vata -> "Paneer in a warm gravy, or extra dal with ghee";
                case pitta -> "Paneer bhurji, mild, or more moong";
                case kapha -> "Chana, sprouted moong, or tofu — keep it spiced and dry";
            };
        };
    }

    private static List<Recipe> breakfasts(Dosha dosha) {
        return switch (dosha) {
            case vata -> List.of(
                    new Recipe("Warm oats with ghee", List.of("Rolled oats cooked in water or milk", "1 tsp ghee", "Soaked almonds", "Dates or ripe banana"), "Eat within an hour of waking."),
                    new Recipe("Moong khichdi", List.of("Soft moong khichdi", "Ghee", "Ginger", "Steamed carrot"))
            );
            case pitta -> List.of(
                    new Recipe("Cooling oats", List.of("Oats with coconut and cardamom", "Sweet ripe fruit (melon or pear)", "Coriander chutney on the side")),
                    new Recipe("Rice ganji / thin pongal", List.of("Soft rice porridge", "Moong dal", "Coconut", "Avoid chilli"))
            );
            case kapha -> List.of(
                    new Recipe("Spiced millet porridge", List.of("Jowar or ragi porridge, cooked thin", "Dry ginger and cinnamon", "A few raisins", "No extra ghee")),
                    new Recipe("Vegetable upma", List.of("Rava or millet upma with extra vegetables", "Mustard, curry leaf, black pepper", "Lemon wedge"))
            );
        };
    }

    private static List<Recipe> lunches(Dosha dosha) {
        return switch (dosha) {
            case vata -> List.of(
                    new Recipe("Rice, dal, and warm sabzi", List.of("White or sona masoori rice", "Moong or masoor dal with ghee", "Cooked bottle gourd or pumpkin", "Buttermilk, not ice-cold")),
                    new Recipe("Soft roti thali", List.of("2 phulkas with ghee", "Moong dal", "Beetroot or carrot sabzi", "Cucumber if digested well"))
            );
            case pitta -> List.of(
                    new Recipe("Rice and cooling dal", List.of("Rice", "Moong dal with coriander and coconut", "Bitter gourd or turai sabzi", "Cucumber raita (not sour)")),
                    new Recipe("Mild thali", List.of("Phulka", "Toor dal, low chilli", "Lauki sabzi", "Sweet lassi if hungry"))
            );
            case kapha -> List.of(
                    new Recipe("Millet plate", List.of("Bajra or jowar roti", "Chana or moong dal, well spiced", "Leafy sabzi (sarson / palak / methi)", "Salad of cucumber and tomato")),
                    new Recipe("Barley khichdi", List.of("Barley-moong khichdi", "Dry ginger and pepper", "Steamed greens", "No extra ghee"))
            );
        };
    }

    private static List<Recipe> dinners(Dosha dosha) {
        return switch (dosha) {
            case vata -> List.of(
                    new Recipe("Khichdi supper", List.of("Moong khichdi", "Ghee", "Steamed vegetables")),
                    new Recipe("Soup and rice", List.of("Warm vegetable soup", "Small bowl of rice", "Light dal")),
                    new Recipe("Soft roti and dal", List.of("1–2 phulkas", "Thin dal", "Cooked greens")),
                    new Recipe("Stew bowl", List.of("Lauki or pumpkin stew", "Rice", "Ginger")),
                    new Recipe("Daliya", List.of("Broken wheat daliya", "Ghee", "Carrot and beans")),
                    new Recipe("Idli and sambar", List.of("2 idlis", "Mild sambar", "Coconut chutney, small")),
                    new Recipe("Again, khichdi", List.of("Moong khichdi", "Ghee", "A squeeze of lime"))
            );
            case pitta -> List.of(
                    new Recipe("Rice and coconut dal", List.of("Rice", "Moong-coconut dal", "Cucumber")),
                    new Recipe("Phulka and lauki", List.of("Phulka", "Lauki sabzi", "Coriander")),
                    new Recipe("Vegetable stew", List.of("Coconut milk vegetable stew", "Appam or rice")),
                    new Recipe("Cooling khichdi", List.of("Moong khichdi", "Coriander", "No chilli")),
                    new Recipe("Mild sambar rice", List.of("Sambar rice, low tamarind", "Beans poriyal")),
                    new Recipe("Roti and turai", List.of("Phulka", "Turai sabzi", "Sweet buttermilk")),
                    new Recipe("Pongal supper", List.of("Ven pongal, light pepper", "Coconut chutney"))
            );
            case kapha -> List.of(
                    new Recipe("Clear soup and millet", List.of("Pepper rasam or vegetable broth", "1 jowar roti")),
                    new Recipe("Light khichdi", List.of("Thin moong khichdi", "Greens", "No ghee")),
                    new Recipe("Grilled vegetables and dal", List.of("Tawa vegetables", "Small dal", "Salad")),
                    new Recipe("Sambar and vegetables", List.of("Thin sambar", "Beans / cabbage", "Skip rice or keep 2 spoons")),
                    new Recipe("Egg white omelette (if eggs)", List.of("Egg white omelette with spinach", "Pepper", "Tomato")),
                    new Recipe("Chilla", List.of("Moong chilla", "Mint chutney", "Cucumber")),
                    new Recipe("Broth bowl", List.of("Chicken or vegetable broth", "Steamed vegetables"))
            );
        };
    }
}
