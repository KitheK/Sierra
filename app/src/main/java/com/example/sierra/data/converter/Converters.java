package com.example.sierra.data.converter;

import androidx.room.TypeConverter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.osmdroid.util.GeoPoint;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Converters {

    private static final Gson gson = new Gson();

    @TypeConverter
    public static String fromGeoPointList(List<GeoPoint> points) {
        if (points == null) return null;
        List<double[]> coords = new ArrayList<>();
        for (GeoPoint p : points) {
            coords.add(new double[]{p.getLatitude(), p.getLongitude(), p.getAltitude()});
        }
        return gson.toJson(coords);
    }

    @TypeConverter
    public static List<GeoPoint> toGeoPointList(String json) {
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<double[]>>(){}.getType();
        List<double[]> coords = gson.fromJson(json, type);
        List<GeoPoint> points = new ArrayList<>();
        if (coords != null) {
            for (double[] c : coords) {
                points.add(new GeoPoint(c[0], c[1], c.length > 2 ? c[2] : 0));
            }
        }
        return points;
    }

    @TypeConverter
    public static String fromStringList(List<String> list) {
        if (list == null) return null;
        return gson.toJson(list);
    }

    @TypeConverter
    public static List<String> toStringList(String json) {
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<String>>(){}.getType();
        return gson.fromJson(json, type);
    }
}
