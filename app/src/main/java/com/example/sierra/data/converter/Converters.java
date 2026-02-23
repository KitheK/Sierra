package com.example.sierra.data.converter;

import androidx.room.TypeConverter;
import com.example.sierra.util.LatLng;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Converters {

    private static final Gson gson = new Gson();

    @TypeConverter
    public static String fromLatLngList(List<LatLng> points) {
        if (points == null) return null;
        List<double[]> coords = new ArrayList<>();
        for (LatLng p : points) {
            coords.add(new double[]{p.latitude, p.longitude});
        }
        return gson.toJson(coords);
    }

    @TypeConverter
    public static List<LatLng> toLatLngList(String json) {
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<double[]>>(){}.getType();
        List<double[]> coords = gson.fromJson(json, type);
        List<LatLng> points = new ArrayList<>();
        if (coords != null) {
            for (double[] c : coords) {
                points.add(new LatLng(c[0], c.length > 1 ? c[1] : 0));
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
