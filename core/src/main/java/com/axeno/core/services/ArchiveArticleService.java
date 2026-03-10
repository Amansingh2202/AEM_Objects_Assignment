package com.axeno.core.services;

import com.google.gson.JsonObject;

public interface ArchiveArticleService {
    JsonObject archiveArticle(String articlePath);
}