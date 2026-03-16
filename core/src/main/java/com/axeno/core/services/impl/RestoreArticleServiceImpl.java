package com.axeno.core.services.impl;

import com.axeno.core.services.RestoreArticleService;
import com.axeno.core.services.ServiceUserResolverService;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.day.cq.wcm.api.WCMException;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = RestoreArticleService.class)
public class RestoreArticleServiceImpl implements RestoreArticleService {

    private static final Logger logger = LoggerFactory.getLogger(RestoreArticleServiceImpl.class);

    private static final String ARCHIVE_PATH = "/content/newshub/us/en/archive";
    private static final String ORIGINAL_PATH_KEY = "originalPath";

    @Reference
    private ServiceUserResolverService resolverService;

    @Override
    public JsonObject restoreArticle(String path) {

        if (path == null || !path.startsWith(ARCHIVE_PATH)) {
            return createError("Invalid path. Article must be inside " + ARCHIVE_PATH);
        }

        try (ResourceResolver resolver = resolverService.getContentWriterResolver()) {

            PageManager manager = resolver.adaptTo(PageManager.class);
            Page archivedPage = manager.getPage(path);

            if (archivedPage == null) {
                return createError("Archived page not found at: " + path);
            }

            ValueMap map = archivedPage.getProperties();
            String originalLocation = map.get(ORIGINAL_PATH_KEY, String.class);

            if (originalLocation == null) {
                return createError("Original path information missing. Cannot restore.");
            }

            if (manager.getPage(originalLocation) != null) {
                return createError("A page already exists at " + originalLocation);
            }

            movePage(manager, archivedPage, originalLocation);

            resolver.commit();

            return createSuccess(path, originalLocation);

        } catch (PersistenceException | WCMException e) {

            logger.error("Error while restoring article {}", path, e);
            return createError("Failed to restore article");
        }
    }

    private void movePage(PageManager manager, Page page, String destination) throws WCMException {
        manager.move(page, destination, null, false, false, null);
    }

    private JsonObject createSuccess(String from, String to) {

        JsonObject json = new JsonObject();
        json.addProperty("success", true);
        json.addProperty("message", "Article restored successfully");
        json.addProperty("restoredFrom", from);
        json.addProperty("restoredTo", to);

        return json;
    }

    private JsonObject createError(String message) {

        JsonObject json = new JsonObject();
        json.addProperty("success", false);
        json.addProperty("message", message);

        return json;
    }
}