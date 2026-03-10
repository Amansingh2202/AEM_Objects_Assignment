package com.axeno.core.config;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "Newshub Article Archiver Configuration")
public @interface ArticleArchiverConfig {

    @AttributeDefinition(
            name = "Scheduler Cron Expression",
            description = "Cron schedule used to run the archive process. Default runs daily at 2:30 AM."
    )
    String scheduler_expression() default "0 30 2 * * ?";

    @AttributeDefinition(
            name = "News Content Root",
            description = "Path where active news articles are stored."
    )
    String news_root() default "/content/newshub/en/news";

    @AttributeDefinition(
            name = "Archive Content Root",
            description = "Location where older articles will be moved for archiving."
    )
    String archive_root() default "/content/newshub/en/archive";

    @AttributeDefinition(
            name = "Archive Threshold (Days)",
            description = "Articles older than this number of days will automatically be archived."
    )
    int days_limit() default 365;

    @AttributeDefinition(
            name = "Processing Batch Size",
            description = "Maximum number of articles to process during one scheduler run."
    )
    int batch_size() default 20;
}