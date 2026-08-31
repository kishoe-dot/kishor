package com.kishor.servlet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.kishor.model.Todo;
import com.kishor.service.TodoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet(urlPatterns = {"/api/todos/*"})
public class TodoServlet extends HttpServlet {
    private final TodoService service = TodoService.getInstance();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        List<Todo> todos = service.getAll();
        try (PrintWriter out = resp.getWriter()) {
            out.print(gson.toJson(todos));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo(); // may be null or / or /{id}/complete
        if (path == null || "/".equals(path)) {
            // create
            String body = readBody(req);
            JsonObject json = gson.fromJson(body, JsonObject.class);
            if (json == null || !json.has("title")) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing title");
                return;
            }
            String title = json.get("title").getAsString();
            Todo added = service.add(title);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.setContentType("application/json;charset=UTF-8");
            try (PrintWriter out = resp.getWriter()) {
                out.print(gson.toJson(added));
            }
            return;
        }

        // /{id}/complete
        String[] parts = path.split("/");
        if (parts.length >= 3 && "complete".equals(parts[2])) {
            try {
                long id = Long.parseLong(parts[1]);
                boolean ok = service.toggleComplete(id);
                if (!ok) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.setContentType("application/json;charset=UTF-8");
                Todo t = service.getById(id);
                try (PrintWriter out = resp.getWriter()) {
                    out.print(gson.toJson(t));
                }
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
            return;
        }

        resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo(); // expected /{id}
        if (path == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        String[] parts = path.split("/");
        if (parts.length >= 2) {
            try {
                long id = Long.parseLong(parts[1]);
                String body = readBody(req);
                JsonObject json = gson.fromJson(body, JsonObject.class);
                if (json == null || !json.has("title")) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing title");
                    return;
                }
                String title = json.get("title").getAsString();
                boolean ok = service.update(id, title);
                if (!ok) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.setContentType("application/json;charset=UTF-8");
                Todo t = service.getById(id);
                try (PrintWriter out = resp.getWriter()) {
                    out.print(gson.toJson(t));
                }
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
            return;
        }
        resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo(); // expected /{id}
        if (path == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        String[] parts = path.split("/");
        if (parts.length >= 2) {
            try {
                long id = Long.parseLong(parts[1]);
                boolean ok = service.delete(id);
                if (!ok) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
            return;
        }
        resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
    }

    private String readBody(HttpServletRequest req) throws IOException {
        try (BufferedReader br = req.getReader()) {
            return br.lines().collect(Collectors.joining(System.lineSeparator()));
        }
    }
}
