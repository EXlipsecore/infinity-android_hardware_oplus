package com.color.inner.view;

import android.view.View;
import java.lang.reflect.Field;

public class ViewWrapper {
    // COUI scroll containers (COUINestedScrollView/COUIScrollView) commit their scroll
    // offset through these accessors. They MUST write View.mScrollX/mScrollY directly:
    // calling the public View.setScrollX/setScrollY re-dispatches to the overridden
    // scrollTo(), which calls back here -> infinite recursion -> StackOverflowError and
    // the list never scrolls. Cache the reflected Field objects once to avoid per-frame
    // reflection lookups at 120Hz.
    private static final Field sScrollXField = findField("mScrollX");
    private static final Field sScrollYField = findField("mScrollY");

    private static Field findField(String name) {
        try {
            Field f = View.class.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    public static void setScrollXForColor(View view, int scrollX) {
        setField(view, sScrollXField, scrollX);
    }

    public static void setScrollYForColor(View view, int scrollY) {
        setField(view, sScrollYField, scrollY);
    }

    private static void setField(View view, Field field, int value) {
        if (view == null || field == null) return;
        try {
            field.setInt(view, value);
        } catch (IllegalAccessException ignored) {
        }
    }
}
