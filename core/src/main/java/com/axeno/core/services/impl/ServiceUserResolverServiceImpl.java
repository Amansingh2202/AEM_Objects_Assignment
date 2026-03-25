package com.axeno.core.services.impl;

import com.axeno.core.services.ServiceUserResolverService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.Map;

@Component(service = ServiceUserResolverService.class)
public class ServiceUserResolverServiceImpl implements ServiceUserResolverService {

    private static final Logger logger = LoggerFactory.getLogger(ServiceUserResolverServiceImpl.class);

    private static final String READER_SERVICE = "content-reader";
    private static final String WRITER_SERVICE = "content-writer";

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public ResourceResolver getContentReaderResolver() {

        ResourceResolver resolver = null;

        try {

            Map<String, Object> params = Collections.singletonMap(
                    ResourceResolverFactory.SUBSERVICE,
                    READER_SERVICE
            );

            resolver = resolverFactory.getServiceResourceResolver(params);

        } catch (LoginException e) {

            logger.error("Unable to obtain reader service resolver", e);
            throw new RuntimeException(e);
        }

        return resolver;
    }

    @Override
    public ResourceResolver getContentWriterResolver() {

        ResourceResolver resolver = null;

        try {

            Map<String, Object> params = Collections.singletonMap(
                    ResourceResolverFactory.SUBSERVICE,
                    WRITER_SERVICE
            );

            resolver = resolverFactory.getServiceResourceResolver(params);

        } catch (LoginException e) {

            logger.error("Unable to obtain writer service resolver", e);
            throw new RuntimeException(e);
        }

        return resolver;
    }
}