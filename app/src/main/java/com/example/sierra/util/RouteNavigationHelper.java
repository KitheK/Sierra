package com.example.sierra.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

import com.example.sierra.data.model.CuratedRoute;
import com.mapbox.geojson.Point;

import java.util.List;
import java.util.Locale;

public final class RouteNavigationHelper {

    private RouteNavigationHelper() {
    }

    public enum NavigationResult {
        STARTED,
        NO_ROUTE_SELECTED,
        INVALID_GEOMETRY,
        NO_NAVIGATION_APP
    }

    public static NavigationResult startNavigation(Context context, CuratedRoute route) {
        if (route == null) {
            return NavigationResult.NO_ROUTE_SELECTED;
        }

        List<LatLng> geometry = route.getGeometry();
        if (geometry == null || geometry.size() < 2) {
            return NavigationResult.INVALID_GEOMETRY;
        }

        Point destination = route.getDestination();
        if (destination == null) {
            destination = Point.fromLngLat(
                    geometry.get(geometry.size() - 1).longitude,
                    geometry.get(geometry.size() - 1).latitude
            );
            route.setDestination(destination);
        }
        String mode = getNavigationMode(route.getActivityType());
        String query = String.format(Locale.US, "%f,%f", destination.latitude(), destination.longitude());

        Intent primaryIntent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse("google.navigation:q=" + query + "&mode=" + mode)
        );
        primaryIntent.setPackage("com.google.android.apps.maps");

        if (canResolve(context.getPackageManager(), primaryIntent)) {
            context.startActivity(primaryIntent);
            return NavigationResult.STARTED;
        }

        Intent fallbackIntent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse("geo:" + query + "?q=" + query)
        );
        if (canResolve(context.getPackageManager(), fallbackIntent)) {
            try {
                context.startActivity(fallbackIntent);
                return NavigationResult.STARTED;
            } catch (ActivityNotFoundException ignored) {
                return NavigationResult.NO_NAVIGATION_APP;
            }
        }
        return NavigationResult.NO_NAVIGATION_APP;
    }

    private static String getNavigationMode(String activityType) {
        if (activityType == null) {
            return "w";
        }
        String normalized = activityType.toLowerCase(Locale.US);
        if ("cycling".equals(normalized)) {
            return "b";
        }
        if ("running".equals(normalized) || "walking".equals(normalized) || "hiking".equals(normalized)) {
            return "w";
        }
        return "d";
    }

    private static boolean canResolve(PackageManager packageManager, Intent intent) {
        List<ResolveInfo> resolveInfos = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
        return resolveInfos != null && !resolveInfos.isEmpty();
    }
}
