package com.axeno.core.servlets;

import com.axeno.core.services.SearchArticleService;
import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;

@Component(service = Servlet.class)
@SlingServletPaths("/bin/newshub/search")
public class SearchArticleServlet extends SlingSafeMethodsServlet {

    @Reference
    private SearchArticleService searchService;

    @Override
    protected void doGet(SlingHttpServletRequest request,
                         SlingHttpServletResponse response) throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String query = request.getParameter("q");

        if (query == null || query.trim().length() == 0) {

            JsonObject errorJson = new JsonObject();
            errorJson.addProperty("error", "Parameter 'q' must not be empty");

            response.setStatus(SlingHttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(errorJson.toString());
            return;
        }

        String cleanedQuery = query.trim();

        JsonObject resultJson = searchService.searchArticles(cleanedQuery);

        response.setStatus(SlingHttpServletResponse.SC_OK);
        response.getWriter().write(resultJson.toString());
    }
}