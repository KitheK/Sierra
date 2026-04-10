package com.example.sierra.data.repository;

import android.content.Context;

import com.example.sierra.data.local.CuratedRoutesLocalDataSource;
import com.example.sierra.data.model.CuratedRoute;

import java.util.List;

public class CuratedRoutesRepository {
    private final CuratedRoutesLocalDataSource localDataSource;

    public CuratedRoutesRepository(Context context) {
        localDataSource = new CuratedRoutesLocalDataSource(context);
    }

    public List<CuratedRoute> getCuratedRoutes() {
        return localDataSource.getCuratedRoutes();
    }
}
