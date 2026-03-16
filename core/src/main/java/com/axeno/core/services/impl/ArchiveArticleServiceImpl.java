package com.axeno.core.services.impl;

import com.axeno.core.services.ArchiveArticleService;
import com.axeno.core.services.ServiceUserResolverService;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.day.cq.wcm.api.WCMException;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = ArchiveArticleService.class)
public class ArchiveArticleServiceImpl implements ArchiveArticleService {

    private static final Logger logger = LoggerFactory.getLogger(ArchiveArticleServiceImpl.class);

    private static final String NEWS_PATH = "/content/newshub/us/en/news";
    private static final String ARCHIVE_PATH = "/content/newshub/us/en/archive";
    private static final String ORIGINAL_PATH_KEY = "originalPath";

    @Reference
    private ServiceUserResolverService resolverService;

    @Override
    public JsonObject archiveArticle(String path) {

        JsonObject responseJson;

        String error = checkPath(path);
        if (error != null) {
            return createError(error);
        }

        String cleanedPath = path.trim();

        try (ResourceResolver resolver = resolverService.getContentWriterResolver()) {

            PageManager manager = resolver.adaptTo(PageManager.class);
            if (manager == null) {
                return createError("PageManager could not be obtained");
            }

            Page page = manager.getPage(cleanedPath);
            if (page == null) {
                return createError("Article page not found");
            }

            Resource content = page.getContentResource();

            if (content != null) {
                ModifiableValueMap map = content.adaptTo(ModifiableValueMap.class);

                if (map == null) {
                    return createError("Unable to update article metadata");
                }

                map.put(ORIGINAL_PATH_KEY, cleanedPath);
            }

            String targetLocation = ARCHIVE_PATH + "/" + page.getName();

            if (manager.getPage(targetLocation) != null) {
                return createError("Article already exists in archive");
            }

            movePage(manager, page, targetLocation);

            resolver.commit();

            responseJson = createSuccess(cleanedPath, targetLocation);

        } catch (PersistenceException e) {
            logger.error("Persistence error while archiving {}", cleanedPath, e);
            responseJson = createError("Persistence problem occurred");
        } catch (WCMException e) {
            logger.error("Error while moving page {}", cleanedPath, e);
            responseJson = createError("Error while archiving article");
        }

        return responseJson;
    }

    private String checkPath(String path) {

        if (path == null || path.trim().length() == 0) {
            return "articlePath is required";
        }

        if (!path.trim().startsWith(NEWS_PATH + "/")) {
            return "Article must be under " + NEWS_PATH;
        }

        return null;
    }

    private void movePage(PageManager manager, Page page, String destination) throws WCMException {
        manager.move(page, destination, null, false, false, null);
    }

    private JsonObject createSuccess(String source, String destination) {

        JsonObject json = new JsonObject();
        json.addProperty("success", true);
        json.addProperty("message", "Article archived successfully");
        json.addProperty("sourcePath", source);
        json.addProperty("destinationPath", destination);

        return json;
    }

    private JsonObject createError(String message) {

        JsonObject json = new JsonObject();
        json.addProperty("success", false);
        json.addProperty("message", message);

        return json;
    }
}