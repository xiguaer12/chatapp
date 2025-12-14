package com.example.chatapp;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// MessageServlet.java
@WebServlet("/message")
public class MessageServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        // 检查用户是否登录
        if (session == null || session.getAttribute("username") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String username = (String) session.getAttribute("username");
        String content = request.getParameter("content");
        String type = request.getParameter("type");

        if (content != null && !content.trim().isEmpty()) {
            // 创建消息对象
            Message message;
            if (type != null) {
                message = new Message(username, content.trim(), type);
            } else {
                message = new Message(username, content.trim());
            }

            // 存储消息
            ServletContext context = getServletContext();
            storeMessage(context, message);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"status\":\"success\",\"messageId\":\"" + message.getId() + "\"}");
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"status\":\"error\",\"message\":\"消息内容不能为空\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 获取消息历史
        ServletContext context = getServletContext();
        List<Message> messages = getMessages(context);

        String since = request.getParameter("since");
        if (since != null) {
            // 获取指定时间之后的消息
            messages = getMessagesSince(context, since);
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < messages.size(); i++) {
            if (i > 0) json.append(",");
            json.append(messages.get(i).toJson());
        }
        json.append("]");

        response.getWriter().write(json.toString());
    }

    @SuppressWarnings("unchecked")
    private List<Message> getMessages(ServletContext context) {
        List<Message> messages = (List<Message>) context.getAttribute("chatMessages");
        if (messages == null) {
            messages = Collections.synchronizedList(new ArrayList<>());
            context.setAttribute("chatMessages", messages);
        }
        return messages;
    }

    @SuppressWarnings("unchecked")
    private void storeMessage(ServletContext context, Message message) {
        List<Message> messages = getMessages(context);
        messages.add(message);

        // 限制消息数量，最多保存500条
        if (messages.size() > 500) {
            messages.remove(0);
        }

        context.setAttribute("chatMessages", messages);

        // 记录消息日志
        addMessageLog(context, message);
    }

    private List<Message> getMessagesSince(ServletContext context, String sinceId) {
        List<Message> allMessages = getMessages(context);
        List<Message> newMessages = new ArrayList<>();

        boolean found = false;
        if (sinceId == null || sinceId.equals("0")) {
            // 返回最后50条消息
            int start = Math.max(0, allMessages.size() - 50);
            return new ArrayList<>(allMessages.subList(start, allMessages.size()));
        }

        for (Message message : allMessages) {
            if (found) {
                newMessages.add(message);
            }
            if (message.getId().equals(sinceId)) {
                found = true;
            }
        }

        return newMessages;
    }

    @SuppressWarnings("unchecked")
    private void addMessageLog(ServletContext context, Message message) {
        List<String> messageLogs = (List<String>) context.getAttribute("messageLogs");
        if (messageLogs == null) {
            messageLogs = new ArrayList<>();
            context.setAttribute("messageLogs", messageLogs);
        }
        messageLogs.add(message.getTimestamp() + " - " + message.getUsername() + ": " + message.getContent());

        // 限制日志数量
        if (messageLogs.size() > 200) {
            messageLogs.remove(0);
        }
    }
}