package com.axeno.core.services.impl;

import com.axeno.core.services.SearchArticleService;
import com.axeno.core.services.ServiceUserResolverService;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

@Component(service = SearchArticleService.class)
public class SearchArticleServiceImpl implements SearchArticleService {

    private static final Logger logger = LoggerFactory.getLogger(SearchArticleServiceImpl.class);

    private static final String NEWS_PATH = "/content/newshub/us/en/news";

    @Reference
    private ServiceUserResolverService resolverService;

    @Reference
    private QueryBuilder queryBuilder;

    @Override
    public JsonObject searchArticles(String keyword) {

        JsonObject resultJson = new JsonObject();
        JsonArray articles = new JsonArray();

        try (ResourceResolver resolver = resolverService.getContentReaderResolver()) {

            Session session = resolver.adaptTo(Session.class);

            if (session == null) {
                return resultJson;
            }

            Query query = createQuery(keyword, session);

            SearchResult result = query.getResult();

            long total = result.getTotalMatches();

            for (Hit hit : result.getHits()) {

                JsonObject article = convertHit(hit);

                if (article != null) {
                    articles.add(article);
                }
            }

            resultJson.addProperty("query", keyword);
            resultJson.addProperty("totalResults", total);
            resultJson.addProperty("resultsReturned", articles.size());
            resultJson.add("results", articles);

        } catch (Exception e) {
            logger.error("Search error for keyword {}", keyword, e);
        }

        return resultJson;
    }

    private Query createQuery(String keyword, Session session) {

        Map<String, String> map = new HashMap<>();

        map.put("path", NEWS_PATH);
        map.put("type", "cq:Page");

        map.put("group.p.or", "true");

        map.put("group.1_property", "jcr:content/jcr:title");
        map.put("group.1_property.operation", "like");
        map.put("group.1_property.value", "%" + keyword + "%");

        map.put("group.2_property", "jcr:content/subtitle");
        map.put("group.2_property.operation", "like");
        map.put("group.2_property.value", "%" + keyword + "%");

        map.put("orderby", "@jcr:content/publishDate");
        map.put("orderby.sort", "desc");

        map.put("p.limit", "10");

        return queryBuilder.createQuery(PredicateGroup.create(map), session);
    }

    private JsonObject convertHit(Hit hit) {

        try {

            Resource page = hit.getResource();

            if (page == null) {
                return null;
            }

            Resource content = page.getChild("jcr:content");

            if (content == null) {
                return null;
            }

            JsonObject obj = new JsonObject();

            obj.addProperty("path", page.getPath());
            obj.addProperty("title", content.getValueMap().get("jcr:title", ""));
            obj.addProperty("subtitle", content.getValueMap().get("subtitle", ""));
            obj.addProperty("url", page.getPath() + ".html");

            Object date = content.getValueMap().get("publishDate");

            String formatted = "";

            if (date instanceof Calendar) {

                Calendar cal = (Calendar) date;

                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

                formatted = format.format(cal.getTime());
            }

            obj.addProperty("publishDate", formatted);

            return obj;

        } catch (Exception e) {
            logger.error("Error converting hit", e);
            return null;
        }
    }
}