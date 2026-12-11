package dev.sp.devices.expandedview;

import bml.api.At;
import bml.api.Bml;
import bml.api.Hook;
import bml.api.This;

/**
 * JHy is a device's contents (document class device_contents; concrete GJP). Its field is_maximized_panel_shown (id 9657) is written by JHy.Hqm(boolean), which
 * runs inside a document write (it asserts write access) and only when the value changes; JHy.jTT() reads it.
 * After it runs, the device's top-level parameter EXPANDED_VIEW (if any) is set to match.
 */
public final class ExpandedViewHooks {
    private ExpandedViewHooks() {}

    static final Bml.Mod MOD = Bml.mod("device-expanded-view-param");
    static final String KEY = "EXPANDED_VIEW";

    private static Class<?> dhb(Object step) {
        Class<?> c = step.getClass();
        while (c != null && !c.getName().endsWith("dhb")) c = c.getSuperclass();
        if (c == null) throw new IllegalStateException("open step is " + step.getClass().getName() + ", not dhb");
        return c;
    }

    /** dhb.LYs(): actions recorded and not yet reverted. */
    private static boolean pending(Object step) throws Exception {
        java.lang.reflect.Method m = dhb(step).getDeclaredMethod("LYs");
        m.setAccessible(true);
        return (Boolean) m.invoke(step);
    }

    /** dhb.iMb = true: the step holds no changes. */
    private static void markEmpty(Object step) throws Exception {
        java.lang.reflect.Field f = dhb(step).getDeclaredField("iMb");
        f.setAccessible(true);
        f.setBoolean(step, true);
    }

    @Hook(id = "device-expanded-view-param-set", target = com.bitwig.flt.document.core.master.device.JHy.class,
          method = "Hqm(Z)V", at = At.BEFORE_RETURN)
    public static void shown(@This Object self) {
        try {
            // self = the device's contents (GJP, what a native device's cAq.edx() returns); its components hold the
            // top-level parameters (as sp-mcp's params(): edx().ogS())
            if (!(self instanceof com.bitwig.flt.document.core.master.device.GJP g)) return;
            boolean open = g.jTT();
            for (Object c : g.ogS()) {
                if (c instanceof bitwig.obf.Ae2 a && KEY.equals(a.ay_())) {
                    // no begin/end edit (a.beI / a.Gef): with them every open/close added an undo step "Change
                    // Expanded View" [measured 2026-12-11], and undoing it left the parameter out of step with the view
                    // The view toggle opens no undo step, so a plain write became its own step "Change Expanded View"
                    // [measured 2026-12-11]. Open a change ourselves, write, mark its step empty, end it: no undo
                    // step is pushed and the value stays (sp-mcp's undoable() opens changes the same way).
                    bitwig.obf.dgR mgr = bitwig.obf.dgR.beI((com.bitwig.ramona.core.jyE) self); // the project's undo manager
                    com.bitwig.ramona.core.oey change = mgr != null ? mgr.kwH() : null;   // its current change context
                    boolean begun = change != null && change.beI(KEY, KEY, false);       // begin (name, description, not long-running)
                    Object step = null;
                    try {
                        step = mgr != null ? mgr.Hqm().unz() : null;                     // the open step (dhb)
                        a.MgQ(open ? 1.0 : 0.0);
                        if (step != null) markEmpty(step);
                    } finally {
                        if (begun) change.beI(false);                                    // end the change
                    }
                    MOD.log(KEY + " -> " + open + " (change begun " + begun + ", step " + (step != null) + ")");
                    return;
                }
            }
        } catch (Throwable t) {
            MOD.log("setting " + KEY + " failed", t);
        }
    }
}
