package com.mcseed.platform.engine;

import com.mcseed.platform.model.SearchJob;

@FunctionalInterface
public interface SearchJobListener {

    void onProgress(SearchJob job);
}
