package com.axeno.core.services;

import com.google.gson.JsonObject;

public interface SearchArticleService {

    JsonObject searchArticles(String keyword);
}
