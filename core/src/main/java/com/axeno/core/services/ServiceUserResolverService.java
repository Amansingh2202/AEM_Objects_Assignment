package com.axeno.core.services;

import org.apache.sling.api.resource.ResourceResolver;

public interface ServiceUserResolverService {

    ResourceResolver getContentReaderResolver();
    ResourceResolver getContentWriterResolver();

}
