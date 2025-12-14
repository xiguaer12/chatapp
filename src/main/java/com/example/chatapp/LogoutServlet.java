package com.example.chatapp;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
// LogoutsServlet.java
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session != null) {
            String username = (String) session.getAttribute("username");

            // 从Context中移除在线用户
            if (username != null) {
                ServletContext context = getServletContext();
                Map<String, User> onlineUsers = getOnlineUsers(context);
                onlineUsers.remove(username);
                context.setAttribute("onlineUsers", onlineUsers);

                // 记录退出日志
                addLoginLog(context, username + " 退出登录");
            }

            // 使session失效
            session.invalidate();
        }

        // 重定向到登录页面
        response.sendRedirect("login.jsp");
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

    @SuppressWarnings("unchecked")
    private void addLoginLog(ServletContext context, String message) {
        List<String> loginLogs = (List<String>) context.getAttribute("loginLogs");
        if (loginLogs == null) {
            loginLogs = new ArrayList<>();
            context.setAttribute("loginLogs", loginLogs);
        }
        loginLogs.add(new Date() + " - " + message);

        if (loginLogs.size() > 100) {
            loginLogs.remove(0);
        }
    }
}