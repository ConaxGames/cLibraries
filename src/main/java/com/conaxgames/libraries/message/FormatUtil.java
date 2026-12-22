package com.conaxgames.libraries.message;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.regex.Pattern;

public final class FormatUtil {

    private static final Pattern FORMAT_CODES = Pattern.compile("[\u00a7&][0-9a-fklmorpst]");
    private static final TreeMap<Integer, String> ROMAN_NUMERALS = new TreeMap<>();

    static {
        ROMAN_NUMERALS.put(1000, "M");
        ROMAN_NUMERALS.put(900, "CM");
        ROMAN_NUMERALS.put(500, "D");
        ROMAN_NUMERALS.put(400, "CD");
        ROMAN_NUMERALS.put(100, "C");
        ROMAN_NUMERALS.put(90, "XC");
        ROMAN_NUMERALS.put(50, "L");
        ROMAN_NUMERALS.put(40, "XL");
        ROMAN_NUMERALS.put(10, "X");
        ROMAN_NUMERALS.put(9, "IX");
        ROMAN_NUMERALS.put(5, "V");
        ROMAN_NUMERALS.put(4, "IV");
        ROMAN_NUMERALS.put(1, "I");
        ROMAN_NUMERALS.put(0, "");
    }

    private FormatUtil() {}

    public static String stripFormatting(String format) {
        if (format == null || format.trim().isEmpty()) return "";
        return FORMAT_CODES.matcher(format).replaceAll("");
    }

    // From 26.4 the client breaks item text wider than 170 pixels itself, 31 characters of normal text stay under that
    public static List<String> wordWrap(String s) {
        return wordWrap(s, 31);
    }

    // Breaks before the word that would go over the limit, and carries the colours on to the next line
    public static List<String> wordWrap(String s, int lineSize) {
        s = s.replaceAll("\\s+$", "");
        List<String> lines = new ArrayList<>();
        String format = "";
        int start = 0;
        int lastSpace = 0;
        int ix = 0;

        while (ix < s.length()) {
            ix = s.indexOf(' ', ix + 1);
            if (ix == -1) ix = s.length();
            String line = s.substring(start, lastSpace);
            if (CC.stripAllColor(s.substring(start, ix)).length() > lineSize && !CC.stripAllColor(line).trim().isEmpty()) {
                lines.add(format + line);
                start = lastSpace + 1;
                format = ChatColor.getLastColors(CC.translate(s.substring(0, start)));
            }
            lastSpace = ix;
        }
        lines.add(format + s.substring(start));
        return lines;
    }

    public static String possessiveString(String str) {
        if (str == null || str.trim().isEmpty()) return "";
        return str + (str.endsWith("s") ? "'" : "'s");
    }

    public static String camelcase(String name) {
        if (name == null || name.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (String part : name.split("[ _]")) {
            if (part.isEmpty()) continue;
            sb.append(Character.toUpperCase(part.charAt(0)));
            sb.append(part.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    public static String formatTps(double tps) {
        double roundedTps = Math.min(tps, 20.0);
        ChatColor color = tps > 18.0 ? ChatColor.GREEN : tps > 16.0 ? ChatColor.YELLOW : ChatColor.RED;
        String asterisk = tps > 20.0 ? "*" : "";
        return color + asterisk + String.format("%.2f", roundedTps);
    }

    public static String toRoman(int number) {
        int l = ROMAN_NUMERALS.floorKey(number);
        if (number == l) return ROMAN_NUMERALS.get(number);
        return ROMAN_NUMERALS.get(l) + toRoman(number - l);
    }

    public static String getItemName(ItemStack item) {
        return item.getType().toString().replace("_", "");
    }

    public static String countdown(Duration duration) {
        if (duration.getSeconds() <= 0) {
            return "Now";
        }
        long days = duration.toDays();
        int hours = (int) (duration.toHours() % 24);
        int minutes = (int) (duration.toMinutes() % 60);
        int seconds = (int) (duration.getSeconds() % 60);
        if (days > 0) {
            return days + (days == 1 ? " day" : " days")
                    + (hours > 0 ? " " + hours + (hours == 1 ? " hour" : " hours") : "");
        }
        if (hours > 0) {
            return hours + (hours == 1 ? " hour" : " hours")
                    + (minutes > 0 ? " " + minutes + (minutes == 1 ? " minute" : " minutes") : "");
        }
        if (minutes > 0) {
            return minutes + (minutes == 1 ? " minute" : " minutes")
                    + (seconds > 0 ? " " + seconds + (seconds == 1 ? " second" : " seconds") : "");
        }
        return seconds + (seconds == 1 ? " second" : " seconds");
    }
}
