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

//LoginServlet.java
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    // 模拟用户数据库（内存中）
    private static final Map<String, String> userDatabase = new HashMap<>();

    static {
        // 初始化几个测试用户
        userDatabase.put("admin", "123456");
        userDatabase.put("user1", "password");
        userDatabase.put("user2", "password");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 跳转到登录页面
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // 验证用户名和密码
        if (isValidUser(username, password)) {
            // 创建用户对象
            User user = new User(username, password);

            // 获取ServletContext
            ServletContext context = getServletContext();

            // 将在线用户列表存储到Context中
            Map<String, User> onlineUsers = getOnlineUsers(context);

            // 检查用户是否已经登录
            if (onlineUsers.containsKey(username)) {
                request.setAttribute("error", "该用户已登录！");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            // 将用户添加到在线列表
            onlineUsers.put(username, user);
            context.setAttribute("onlineUsers", onlineUsers);

            // 创建Session并存储用户信息
            HttpSession session = request.getSession();
            session.setAttribute("currentUser", user);
            session.setAttribute("username", username);

            // 设置session超时时间（30分钟）
            session.setMaxInactiveInterval(30 * 60);

            // 记录登录日志到Context
            addLoginLog(context, username + " 登录成功");

            // 重定向到聊天室页面
            response.sendRedirect("chatroom.jsp");
        } else {
            request.setAttribute("error", "用户名或密码错误！");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }

    private boolean isValidUser(String username, String password) {
        if (username == null || password == null || username.trim().isEmpty()) {
            return false;
        }
        String storedPassword = userDatabase.get(username.trim());
        return storedPassword != null && storedPassword.equals(password);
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

        // 限制日志数量，最多保存100条
        if (loginLogs.size() > 100) {
            loginLogs.remove(0);
        }
    }
}