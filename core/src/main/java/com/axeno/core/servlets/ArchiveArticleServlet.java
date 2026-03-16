package com.axeno.core.servlets;

import com.axeno.core.services.ArchiveArticleService;
import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.io.IOException;


@Component(service = Servlet.class)
@SlingServletPaths("/bin/newshub/archive")
public class ArchiveArticleServlet extends SlingAllMethodsServlet {

    @Reference
    private ArchiveArticleService archiveService;

    @Override
    protected void doPost(SlingHttpServletRequest request,
                          SlingHttpServletResponse response) throws IOException {


        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");


        String path = request.getParameter("articlePath");

        JsonObject responseJson;

        if (path == null || path.trim().isEmpty()) {

            responseJson = new JsonObject();
            responseJson.addProperty("success", false);
            responseJson.addProperty("message", "Article path is missing");

            response.setStatus(SlingHttpServletResponse.SC_BAD_REQUEST);

        } else {

            responseJson = archiveService.archiveArticle(path);

            boolean isSuccessful = false;

            if (responseJson.has("success")) {
                isSuccessful = responseJson.get("success").getAsBoolean();
            }

            if (isSuccessful) {
                response.setStatus(SlingHttpServletResponse.SC_OK);
            } else {
                response.setStatus(SlingHttpServletResponse.SC_BAD_REQUEST);
            }
        }


        response.getWriter().write(responseJson.toString());
    }
}