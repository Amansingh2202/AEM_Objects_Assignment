package com.axeno.core.services;

import com.google.gson.JsonObject;

public interface RestoreArticleService {
    JsonObject restoreArticle(String archivePath);
}