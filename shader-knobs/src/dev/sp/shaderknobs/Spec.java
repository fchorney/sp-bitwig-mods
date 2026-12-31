package dev.sp.shaderknobs;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What a shader says about its numbers, in comment lines of its own source:
 *
 * <pre>
 * // @knob audioLow.x = pow10(A)     a parameter by key (see the device), optionally through pow10() and log2()
 * // @knob audioMedium.w = 1         or a fixed number
 * // @alive audioMedium.w            the engine's block counts as filled when this number is above 0
 * </pre>
 *
 * Slots: audioLow, audioMedium, audioHigh, ctl (.x .y .z .w). Slots not named are 0.
 */
final class Spec {
    static final Spec NONE = new Spec();
    private static final String[] NAMES = {"audioLow", "audioMedium", "audioHigh", "ctl"};
    private static final int SLOTS = 16;
    private static final Pattern LINE = Pattern.compile("(?m)^\\s*//\\s*@(knob|alive)\\s+(\\w+)\\.([xyzw])\\s*(?:=\\s*(.+?))?\\s*$");

    private record Knob(int slot, String expression) {}

    private final List<Knob> knobs = new ArrayList<>();
    int alive;

    static Spec parse(String source) {
        Spec spec = new Spec();
        boolean alive = false;
        Matcher m = LINE.matcher(source);
        while (m.find()) {
            int group = java.util.Arrays.asList(NAMES).indexOf(m.group(2));
            int slot = group * 4 + "xyzw".indexOf(m.group(3));
            if (group < 0) throw new IllegalArgumentException("no shader slot " + m.group(2) + "." + m.group(3));
            if (m.group(1).equals("alive")) { spec.alive = slot; alive = true; }
            else if (m.group(4) != null) spec.knobs.add(new Knob(slot, m.group(4)));
        }
        if (spec.knobs.isEmpty()) return NONE;
        if (!alive) spec.alive = spec.knobs.get(0).slot();
        return spec;
    }

    /** The numbers for this device's current knob values. Top-level parameters only. */
    float[] values(com.bitwig.flt.document.core.master.device.AxS device) {
        java.util.Map<String, Double> params = new java.util.HashMap<>();
        for (Object c : device.puu().SQN()) {
            if (!(c instanceof bitwig.obf.bDH p)) continue;
            if (p instanceof bitwig.obf.Opy v) params.put(p.ax_(), (double) v.hUR());        // a decimal's value
            else if (p instanceof bitwig.obf.RSJ x) params.put(p.ax_(), (double) x.UNj()); // a choice's id
        }
        float[] out = new float[SLOTS];
        for (Knob k : knobs) out[k.slot()] = (float) evaluate(k.expression(), params);
        return out;
    }

    private static double evaluate(String e, java.util.Map<String, Double> params) {
        e = e.trim();
        if (e.startsWith("pow10(") && e.endsWith(")")) return Math.pow(10, evaluate(e.substring(6, e.length() - 1), params));
        if (e.startsWith("log2(") && e.endsWith(")")) return Math.log(evaluate(e.substring(5, e.length() - 1), params)) / Math.log(2);
        Double v = params.get(e);
        if (v != null) return v;
        try { return Double.parseDouble(e); }
        catch (NumberFormatException x) { throw new IllegalStateException("no parameter " + e); }
    }
}
