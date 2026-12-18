package net.torosamy.torosamyHeads.utils;

import me.clip.placeholderapi.PlaceholderAPI;
import net.torosamy.torosamyHeads.TorosamyHeads;
import org.bukkit.entity.Player;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

public final class DropFormula {
    private static final Set<String> WARNED = new HashSet<>();

    private DropFormula() {
    }

    public static void clearWarnings() {
        WARNED.clear();
    }

    /**
     * 计算自定义掉率公式，返回 0~1 的结果；公式为空或解析失败时返回 null（调用方回退默认掉率）
     */
    public static Double evaluate(String formula, Player player, double base, int lootingLevel, double lootingRate) {
        if (formula == null || formula.isBlank()) {
            return null;
        }

        String text = formula
                .replace("{base}", format(base))
                .replace("{looting}", String.valueOf(lootingLevel))
                .replace("{looting_rate}", format(lootingRate));

        if (player != null) {
            try {
                text = PlaceholderAPI.setPlaceholders(player, text);
            } catch (Throwable throwable) {
                warn(formula);
                return null;
            }
        }

        try {
            double value = new Parser(text).parse();
            if (!Double.isFinite(value)) {
                warn(formula);
                return null;
            }
            return Math.max(0.0D, Math.min(1.0D, value));
        } catch (IllegalArgumentException exception) {
            warn(formula);
            return null;
        }
    }

    private static String format(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    private static void warn(String formula) {
        if (!WARNED.add(formula)) {
            return;
        }
        TorosamyHeads plugin = TorosamyHeads.getInstance();
        if (plugin != null) {
            plugin.getLogger().warning("掉率公式解析失败，已回退默认掉率: " + formula);
        }
    }

    private static final class Parser {
        private final String input;
        private int pos;

        private Parser(String input) {
            this.input = input;
        }

        private double parse() {
            skipWhitespace();
            if (pos >= input.length()) {
                throw new IllegalArgumentException();
            }
            double value = parseExpression();
            skipWhitespace();
            if (pos != input.length()) {
                throw new IllegalArgumentException();
            }
            return value;
        }

        private double parseExpression() {
            double value = parseTerm();
            while (true) {
                skipWhitespace();
                if (match('+')) {
                    value += parseTerm();
                } else if (match('-')) {
                    value -= parseTerm();
                } else {
                    return value;
                }
            }
        }

        private double parseTerm() {
            double value = parsePrimary();
            while (true) {
                skipWhitespace();
                if (match('*')) {
                    value *= parsePrimary();
                } else if (match('/')) {
                    value /= parsePrimary();
                } else {
                    return value;
                }
            }
        }

        private double parsePrimary() {
            skipWhitespace();
            if (match('(')) {
                double value = parseExpression();
                skipWhitespace();
                if (!match(')')) {
                    throw new IllegalArgumentException();
                }
                return value;
            }
            if (match('+')) {
                return parsePrimary();
            }
            if (match('-')) {
                return -parsePrimary();
            }

            int start = pos;
            boolean dotSeen = false;
            while (pos < input.length()) {
                char c = input.charAt(pos);
                if (Character.isDigit(c)) {
                    pos++;
                } else if (c == '.' && !dotSeen) {
                    dotSeen = true;
                    pos++;
                } else {
                    break;
                }
            }
            if (start == pos) {
                throw new IllegalArgumentException();
            }
            try {
                return Double.parseDouble(input.substring(start, pos));
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException();
            }
        }

        private void skipWhitespace() {
            while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
                pos++;
            }
        }

        private boolean match(char c) {
            if (pos < input.length() && input.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }
    }
}
