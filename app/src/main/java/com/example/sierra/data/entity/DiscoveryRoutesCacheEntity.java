package com.example.sierra.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "discovery_routes_cache")
public class DiscoveryRoutesCacheEntity {

    @PrimaryKey
    @NonNull
    public String cacheKey;

    public long fetchedAtMillis;

    /** JSON array of {@link com.example.sierra.data.dto.TilesetRouteCacheDto}. */
    @NonNull
    public String routesJson;
}
