package dev.sp.devices.expandedview;

import bml.api.At;
import bml.api.Bml;
import bml.api.Hook;
import bml.api.This;

/**
 * iyP is a device's contents (document class device_contents; concrete SaG). Its field is_maximized_panel_shown (id 9657) is written by iyP.ejd(boolean), which
 * runs inside a document write (it asserts write access) and only when the value changes; iyP.BNq() reads it.
 * After it runs, the device's top-level parameter EXPANDED_VIEW (if any) is set to match.
 *
 * The parameter is saved with the project but the field is not: a project saved with the view open loads with the field
 * false and the parameter On [measured 2026-12-28], so the same match is made when a device finishes loading (SaG.cf_).
 */
public final class ExpandedViewHooks {
    private ExpandedViewHooks() {}

    static final Bml.Mod MOD = Bml.mod("device-expanded-view-param");
    static final String KEY = "EXPANDED_VIEW";

    @Hook(id = "device-expanded-view-param-set", target = com.bitwig.flt.document.core.master.device.iyP.class,
          method = "ejd(Z)V", at = At.BEFORE_RETURN)
    public static void shown(@This Object self) {
        sync(self);
    }

    @Hook(id = "device-expanded-view-param-load", target = com.bitwig.flt.document.core.master.device.SaG.class,
          method = "cf_()V", at = At.BEFORE_RETURN)
    public static void loaded(@This Object self) {
        sync(self);
    }

    private static void sync(Object self) {
        try {
            // self = the device's contents (SaG, what a native device's Oug.puu() returns); its components hold the
            // top-level parameters (as sp-mcp's params(): puu().SQN())
            if (!(self instanceof com.bitwig.flt.document.core.master.device.SaG g)) return;
            boolean open = g.BNq();
            for (Object c : g.SQN()) {
                if (c instanceof bitwig.obf.bDH a && KEY.equals(a.ax_())) {
                    if ((a.JhA() >= 0.5) == open) return;
                    // no begin/end edit (a.cfM / a.MRY): with them every open/close added an undo step "Change
                    // Expanded View" [measured 2026-12-11], and undoing it left the parameter out of step with the view
                    // The view toggle opens no undo step, so a plain write became its own step "Change Expanded View"
                    // [measured 2026-12-11]. Open a change ourselves, write, mark its step empty, end it: no undo
                    // step is pushed and the value stays (sp-mcp's undoable() opens changes the same way).
                    bitwig.obf.dfI mgr = bitwig.obf.dfI.cfM((com.bitwig.ramona.core.AVL) self); // the project's undo manager
                    com.bitwig.ramona.core.XKG change = mgr != null ? mgr.ERO() : null;   // its current change context
                    boolean begun = change != null && change.cfM(KEY, KEY, false);       // begin (name, description, not long-running)
                    bitwig.obf.dfT step = null;
                    try {
                        step = mgr != null ? mgr.ejd().UNj() : null;                     // the open step (dfT)
                        a.FzB(open ? 1.0 : 0.0);
                        if (step != null) step.TtY = true;                             // the step holds no changes (private; the build opens it)
                    } finally {
                        if (begun) change.cfM(false);                                    // end the change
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
