package webber.vsb.agent.schedule;

import java.util.ArrayList;
import java.util.List;

public class CronField {
    private final int min;
    private final int max;
    private final List<int[]> ranges = new ArrayList<int[]>();

    public CronField(int min, int max) {
        this.min = min;
        this.max = max;
    }

    public static CronField parse(String expr, int min, int max) {
        CronField field = new CronField(min, max);
        if (expr == null || expr.trim().isEmpty() || "*".equals(expr.trim())) {
            field.ranges.add(new int[] { min, max, 1 });
            return field;
        }
        String[] parts = expr.split(",");
        for (String part : parts) {
            String token = part.trim();
            if (token.isEmpty()) {
                continue;
            }
            if (token.contains("/")) {
                String[] stepParts = token.split("/");
                String base = stepParts[0].trim();
                int step = parseInt(stepParts.length > 1 ? stepParts[1].trim() : "1", 1);
                if ("*".equals(base)) {
                    field.ranges.add(new int[] { min, max, step });
                } else if (base.contains("-")) {
                    int[] range = parseRange(base, min, max);
                    field.ranges.add(new int[] { range[0], range[1], step });
                } else {
                    int value = parseInt(base, min);
                    field.ranges.add(new int[] { value, max, step });
                }
            } else if (token.contains("-")) {
                int[] range = parseRange(token, min, max);
                field.ranges.add(new int[] { range[0], range[1], 1 });
            } else {
                int value = parseInt(token, min);
                field.ranges.add(new int[] { value, value, 1 });
            }
        }
        return field;
    }

    public boolean matches(int value) {
        if (value < min || value > max) {
            return false;
        }
        for (int[] range : ranges) {
            int start = range[0];
            int end = range[1];
            int step = range[2];
            if (value < start || value > end) {
                continue;
            }
            if ((value - start) % step == 0) {
                return true;
            }
        }
        return false;
    }

    private static int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private static int[] parseRange(String token, int min, int max) {
        String[] rangeParts = token.split("-");
        int start = min;
        int end = max;
        if (rangeParts.length > 0) {
            start = parseInt(rangeParts[0].trim(), min);
        }
        if (rangeParts.length > 1) {
            end = parseInt(rangeParts[1].trim(), max);
        }
        if (start < min) start = min;
        if (end > max) end = max;
        if (start > end) {
            int tmp = start;
            start = end;
            end = tmp;
        }
        return new int[] { start, end };
    }
}
