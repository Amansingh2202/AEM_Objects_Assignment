package com.axeno.core.schedulers;

import com.axeno.core.config.ArticleArchiverConfig;
import com.axeno.core.services.ArchiveArticleService;
import com.axeno.core.services.ServiceUserResolverService;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Calendar;
import java.util.Iterator;

import static org.apache.xmlbeans.impl.util.XsTypeConverter.printDateTime;

@Component(service = Runnable.class, immediate = true)
@Designate(ocd = ArticleArchiverConfig.class)
public class ArticleArchiveScheduler implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(ArticleArchiveScheduler.class);

    private ArticleArchiverConfig schedulerConfig;

    @Reference
    private ServiceUserResolverService resolverService;

    @Reference
    private ArchiveArticleService archiveService;

    @Activate
    @Modified
    protected void activate(ArticleArchiverConfig config) {
        this.schedulerConfig = config;
    }

    @Override
    public void run() {

        logger.info("Article archive scheduler started");

        int archived = 0;
        int failed = 0;

        try (ResourceResolver resolver = resolverService.getContentWriterResolver()) {

            Iterator<Resource> resources = getOldArticles(resolver);

            while (resources.hasNext()) {

                Resource articleContent = resources.next();

                String pagePath = articleContent.getParent().getPath();

                JsonObject result = archiveService.archiveArticle(pagePath);

                boolean success = result.get("success").getAsBoolean();

                if (success) {
                    archived++;
                } else {
                    failed++;
                    logger.error("Archiving failed for {} : {}", pagePath,
                            result.get("message").getAsString());
                }
            }

            logger.info("Archive job completed. Success: {}, Failed: {}", archived, failed);

        } catch (Exception e) {

            logger.error("Error while running archive scheduler", e);
        }
    }

    private Iterator<Resource> getOldArticles(ResourceResolver resolver) {

        Calendar dateLimit = Calendar.getInstance();
        dateLimit.add(Calendar.DAY_OF_YEAR, -schedulerConfig.days_limit());

        String sqlQuery =
                "SELECT * FROM [cq:PageContent] AS c WHERE ISDESCENDANTNODE(c, '" +
                        schedulerConfig.news_root() +
                        "') AND c.[cq:lastReplicated_publish] < CAST('" +
                        printDateTime(dateLimit) + "' AS DATE)";

        return resolver.findResources(sqlQuery, "JCR-SQL2");
    }
}