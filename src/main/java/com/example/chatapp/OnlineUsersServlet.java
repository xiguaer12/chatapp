package com.example.chatapp;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// OnlineUsersServlet.java
@WebServlet("/onlineUsers")
public class OnlineUsersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletContext context = getServletContext();
        Map<String, User> onlineUsers = getOnlineUsers(context);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        StringBuilder json = new StringBuilder("{\"count\":").append(onlineUsers.size()).append(",\"users\":[");
        int i = 0;
        for (String username : onlineUsers.keySet()) {
            if (i++ > 0) json.append(",");
            json.append("\"").append(username).append("\"");
        }
        json.append("]}");

        response.getWriter().write(json.toString());
    }

    @SuppressWarnings("unchecked")
    private Map<String, User> getOnlineUsers(ServletContext context) {
        Map<String, User> onlineUsers = (Map<String, User>) context.getAttribute("onlineUsers");
        if (onlineUsers == null) {
            onlineUsers = new ConcurrentHashMap<>();
            context.setAttribute("onlineUsers", onlineUsers);
        }
        return onlineUsers;
    }
}