/*
 * CSSR — Compact Shorts Search Results
 * Andrea RVX extension integration prototype.
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.extension.youtube.patches.shorts;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.youtube.settings.Settings;

/**
 * Runtime hook for compacting detected Shorts-only search grids on landscape tablets.
 * Controlled by Settings.CSSR_COMPACT_SHORTS_SEARCH.
 *
 * Experimental: the RecyclerView class descriptor and search-results ID heuristic
 * must be validated against the target YouTube APK before release.
 */
public final class CssrShortsSearch {
    private static final String RESULTS_ID = "results";
    private static final int MIN_VISIBLE_ITEMS = 3;
    private static final float MIN_MATCH_RATIO = 0.80f;
    private static final float MAX_PORTRAIT_RATIO = 0.92f;
    private static final int MAX_SCAN_DEPTH = 7;
    private static final Map<RecyclerView, OriginalLayout> ORIGINALS = new WeakHashMap<>();

    private CssrShortsSearch() {}

    public static void onRecyclerViewDraw(RecyclerView list, Canvas ignoredCanvas) {
        if (list == null) return;
        try {
            RecyclerView.LayoutManager manager = list.getLayoutManager();
            if (manager == null) return;

            if (!Settings.CSSR_COMPACT_SHORTS_SEARCH.get()
                    || !isLandscapeTablet(list.getContext())
                    || !isResultsList(list)) {
                restoreIfNeeded(list, manager);
                return;
            }

            if (looksLikeShortsOnlyGrid(list)) enforceHorizontalStrip(list, manager);
            else if (hasEnoughEvidenceOfMixedResults(list)) restoreIfNeeded(list, manager);
        } catch (Throwable ignored) {
            // CSSR is optional; never allow a heuristic failure to crash YouTube.
        }
    }

    private static boolean isLandscapeTablet(Context context) {
        Configuration c = context.getResources().getConfiguration();
        return c.orientation == Configuration.ORIENTATION_LANDSCAPE
                && (c.screenWidthDp >= 600 || c.smallestScreenWidthDp >= 600);
    }

    private static boolean isResultsList(RecyclerView list) {
        try {
            int id = list.getId();
            return id != View.NO_ID && RESULTS_ID.equals(list.getResources().getResourceEntryName(id));
        } catch (Throwable ignored) { return false; }
    }

    private static boolean looksLikeShortsOnlyGrid(RecyclerView list) {
        int visible = 0, matches = 0;
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE ||
                    child.getWidth() <= 0 || child.getHeight() <= 0) continue;
            visible++;
            if (countPortraitThumbnails(child, 0) == 1) matches++;
        }
        return visible >= MIN_VISIBLE_ITEMS && matches >= MIN_VISIBLE_ITEMS
                && ((float) matches / visible) >= MIN_MATCH_RATIO;
    }

    private static boolean hasEnoughEvidenceOfMixedResults(RecyclerView list) {
        int visible = 0, matches = 0;
        for (int i = 0; i < list.getChildCount(); i++) {
            View child = list.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE ||
                    child.getWidth() <= 0 || child.getHeight() <= 0) continue;
            visible++;
            if (countPortraitThumbnails(child, 0) == 1) matches++;
        }
        return visible >= MIN_VISIBLE_ITEMS && ((float) matches / visible) < MIN_MATCH_RATIO;
    }

    private static int countPortraitThumbnails(View v, int depth) {
        if (v == null || depth > MAX_SCAN_DEPTH || v.getVisibility() != View.VISIBLE) return 0;
        int w = v.getWidth(), h = v.getHeight();
        if (w > 0 && h >= dp(v.getContext(), 96) && ((float) w / h) <= MAX_PORTRAIT_RATIO
                && v.getClipToOutline()) return 1;
        if (!(v instanceof ViewGroup)) return 0;
        ViewGroup group = (ViewGroup) v;
        int count = 0;
        for (int i = 0; i < group.getChildCount() && count <= 1; i++)
            count += countPortraitThumbnails(group.getChildAt(i), depth + 1);
        return count;
    }

    private static int dp(Context c, int value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    private static void enforceHorizontalStrip(RecyclerView list, RecyclerView.LayoutManager manager) {
        OriginalLayout old = ORIGINALS.get(list);
        if (old == null || old.manager != manager) {
            int orientation = RecyclerView.VERTICAL, span = 1;
            if (manager instanceof LinearLayoutManager)
                orientation = ((LinearLayoutManager) manager).getOrientation();
            if (manager instanceof GridLayoutManager)
                span = ((GridLayoutManager) manager).getSpanCount();
            old = new OriginalLayout(manager, orientation, span);
            ORIGINALS.put(list, old);
        }
        if (manager instanceof GridLayoutManager) {
            GridLayoutManager grid = (GridLayoutManager) manager;
            if (grid.getSpanCount() != 1) grid.setSpanCount(1);
            if (grid.getOrientation() != RecyclerView.HORIZONTAL)
                grid.setOrientation(RecyclerView.HORIZONTAL);
        } else if (manager instanceof LinearLayoutManager) {
            LinearLayoutManager linear = (LinearLayoutManager) manager;
            if (linear.getOrientation() != RecyclerView.HORIZONTAL)
                linear.setOrientation(RecyclerView.HORIZONTAL);
        }
    }

    private static void restoreIfNeeded(RecyclerView list, RecyclerView.LayoutManager manager) {
        OriginalLayout old = ORIGINALS.get(list);
        if (old == null) return;
        if (old.manager != manager) { ORIGINALS.remove(list); return; }
        if (manager instanceof GridLayoutManager) {
            GridLayoutManager grid = (GridLayoutManager) manager;
            if (grid.getOrientation() != old.orientation) grid.setOrientation(old.orientation);
            if (grid.getSpanCount() != old.spanCount) grid.setSpanCount(old.spanCount);
        } else if (manager instanceof LinearLayoutManager) {
            LinearLayoutManager linear = (LinearLayoutManager) manager;
            if (linear.getOrientation() != old.orientation) linear.setOrientation(old.orientation);
        }
        ORIGINALS.remove(list);
    }

    private static final class OriginalLayout {
        final RecyclerView.LayoutManager manager;
        final int orientation, spanCount;
        OriginalLayout(RecyclerView.LayoutManager manager, int orientation, int spanCount) {
            this.manager = manager;
            this.orientation = orientation;
            this.spanCount = spanCount;
        }
    }
}
