package com.draxer.draxsort;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.fml.ModList;

/**
 * Filtros del buscador (cliente y servidor usan el mismo).
 * <ul>
 *   <li>{@code texto}: nombre o id del ítem.</li>
 *   <li>{@code @mod}: id o nombre del mod ({@code @minecraft}, {@code @factoria}).</li>
 *   <li>{@code #tag}: tag del ítem ({@code #ores}, {@code #logs}); acepta alias en español ({@code #minerales}).</li>
 *   <li>{@code $encantamiento}: ítems o libros con ese encantamiento ({@code $filo}, {@code $mending}).</li>
 *   <li>{@code -algo}: excluye (se combina con lo anterior: {@code -@minecraft}).</li>
 *   <li>Varias palabras = todas deben cumplirse; {@code |} separa alternativas ({@code #ores | #ingots}).</li>
 * </ul>
 */
public final class SearchFilter {
    /** Alias en español de los tags más comunes. */
    private static final Map<String, String> TAG_ALIASES = Map.ofEntries(
            Map.entry("minerales", "ores"), Map.entry("menas", "ores"), Map.entry("lingotes", "ingots"),
            Map.entry("pepitas", "nuggets"), Map.entry("gemas", "gems"), Map.entry("polvos", "dusts"),
            Map.entry("troncos", "logs"), Map.entry("madera", "logs"), Map.entry("tablones", "planks"),
            Map.entry("semillas", "seeds"), Map.entry("comida", "foods"), Map.entry("herramientas", "tools"),
            Map.entry("armas", "swords"), Map.entry("espadas", "swords"), Map.entry("picos", "pickaxes"),
            Map.entry("hachas", "axes"), Map.entry("palas", "shovels"), Map.entry("azadas", "hoes"),
            Map.entry("armaduras", "armor"), Map.entry("lana", "wool"), Map.entry("piedra", "stone"),
            Map.entry("tierra", "dirt"), Map.entry("arena", "sand"), Map.entry("vidrio", "glass"),
            Map.entry("cristal", "glass"), Map.entry("flores", "flowers"), Map.entry("hojas", "leaves"),
            Map.entry("brotes", "saplings"), Map.entry("colorantes", "dyes"), Map.entry("tintes", "dyes"),
            Map.entry("bloques", "storage_blocks"), Map.entry("cultivos", "crops"), Map.entry("pescado", "fishes"),
            Map.entry("carne", "meat"), Map.entry("velas", "candles"), Map.entry("camas", "beds"),
            Map.entry("alfombras", "wool_carpets"), Map.entry("lana_carpeta", "wool_carpets"),
            Map.entry("cofres", "chests"), Map.entry("barriles", "barrels"), Map.entry("varas", "rods"),
            Map.entry("cuerdas", "strings"), Map.entry("huesos", "bones"), Map.entry("plumas", "feathers"),
            Map.entry("cuero", "leathers"), Map.entry("pociones", "potions"), Map.entry("musica", "music_discs"));

    private enum Kind { TEXT, MOD, TAG, ENCHANT }

    private record Term(Kind kind, String value, boolean negated) {}

    private static String cachedQuery = null;
    private static List<List<Term>> cachedParsed = List.of();

    private SearchFilter() {}

    /** ¿El ítem cumple la búsqueda? Una búsqueda vacía no marca nada (devuelve false). */
    public static boolean matches(ItemStack stack, String rawQuery) {
        if (stack.isEmpty()) return false;
        List<List<Term>> groups = parse(rawQuery);
        if (groups.isEmpty()) return false;
        for (List<Term> group : groups) {
            if (group.isEmpty()) continue;
            boolean all = true;
            for (Term term : group) {
                if (test(stack, term) == term.negated()) {
                    all = false;
                    break;
                }
            }
            if (all) return true;
        }
        return false;
    }

    private static synchronized List<List<Term>> parse(String rawQuery) {
        String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        if (query.equals(cachedQuery)) return cachedParsed;
        List<List<Term>> groups = new ArrayList<>();
        for (String part : query.split("\\|")) {
            List<Term> terms = new ArrayList<>();
            for (String word : part.trim().split("\\s+")) {
                if (word.isEmpty()) continue;
                boolean negated = word.startsWith("-") || word.startsWith("!");
                if (negated) word = word.substring(1);
                if (word.isEmpty()) continue;
                Kind kind = switch (word.charAt(0)) {
                    case '@' -> Kind.MOD;
                    case '#' -> Kind.TAG;
                    case '$' -> Kind.ENCHANT;
                    default -> Kind.TEXT;
                };
                String value = kind == Kind.TEXT ? word : word.substring(1);
                if (kind == Kind.TAG) value = TAG_ALIASES.getOrDefault(value, value);
                if (value.isEmpty() && kind != Kind.ENCHANT) continue; // "@" o "#" solos todavía no filtran
                terms.add(new Term(kind, value, negated));
            }
            if (!terms.isEmpty()) groups.add(terms);
        }
        cachedQuery = query;
        cachedParsed = groups;
        return groups;
    }

    private static boolean test(ItemStack stack, Term term) {
        String value = term.value();
        return switch (term.kind()) {
            case TEXT -> stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(value)
                    || BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().contains(value);
            case MOD -> {
                String namespace = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
                if (namespace.contains(value)) yield true;
                yield ModList.get().getModContainerById(namespace)
                        .map(c -> c.getModInfo().getDisplayName().toLowerCase(Locale.ROOT).contains(value))
                        .orElse(false);
            }
            case TAG -> BuiltInRegistries.ITEM.wrapAsHolder(stack.getItem()).tags().anyMatch(tag -> {
                Identifier id = tag.location();
                return value.contains(":") ? id.toString().contains(value) : id.getPath().contains(value);
            });
            case ENCHANT -> hasEnchant(stack.get(DataComponents.ENCHANTMENTS), value)
                    || hasEnchant(stack.get(DataComponents.STORED_ENCHANTMENTS), value);
        };
    }

    private static boolean hasEnchant(ItemEnchantments enchantments, String value) {
        if (enchantments == null || enchantments.isEmpty()) return false;
        if (value.isEmpty()) return true; // "$" solo: cualquier cosa encantada
        for (var entry : enchantments.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            String name = Enchantment.getFullname(holder, entry.getIntValue()).getString().toLowerCase(Locale.ROOT);
            if (name.contains(value)) return true;
            if (holder.unwrapKey().map(k -> k.identifier().toString().contains(value)).orElse(false)) return true;
        }
        return false;
    }
}
