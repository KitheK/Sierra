package com.example.sierra.util;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.sierra.model.TilesetRouteItem;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Derives display tags for routes (Figma-style chips) from metadata and text.
 */
public final class RouteTagHelper {

    private RouteTagHelper() {}

    @NonNull
    public static List<String> deriveTagsForTileset(@Nullable TilesetRouteItem route) {
        if (route == null) {
            return new ArrayList<>();
        }
        Set<String> tags = new LinkedHashSet<>();
        String diff = route.difficulty != null ? route.difficulty.trim() : "";
        if (!diff.isEmpty()) {
            tags.add(diff);
        }
        String act = route.activityType != null ? route.activityType.trim() : "";
        if (!act.isEmpty()) {
            tags.add(act);
        }
        String blob = ((route.name != null ? route.name : "") + " "
                + (route.description != null ? route.description : "")).toLowerCase(Locale.US);
        if (blob.contains("lake") || blob.contains("waterfront")) tags.add("Lake");
        if (blob.contains("forest") || blob.contains("wood")) tags.add("Forest");
        if (blob.contains("park")) tags.add("Park");
        if (blob.contains("urban") || blob.contains("city")) tags.add("Urban");
        if (blob.contains("mountain") || blob.contains("peak") || blob.contains("summit")) tags.add("Summit");
        if (blob.contains("kid") || blob.contains("family")) tags.add("Family-friendly");
        if (tags.size() < 2 && route.elevationGainMeters != null && route.elevationGainMeters > 200) {
            tags.add("Elevation");
        }
        return new ArrayList<>(tags);
    }

    @NonNull
    public static List<String> deriveTagsFromText(
            @Nullable String name,
            @Nullable String description,
            @Nullable String difficulty,
            @Nullable String activityType
    ) {
        TilesetRouteItem fake = new TilesetRouteItem(
                "x",
                name != null ? name : "",
                description != null ? description : "",
                0,
                0,
                difficulty != null ? difficulty : "",
                activityType != null ? activityType : "",
                0f,
                null,
                null
        );
        return deriveTagsForTileset(fake);
    }
}
