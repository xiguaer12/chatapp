<%-- chatroom.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.example.chatapp.User" %>
<html>
<head>
    <title>在线聊天室</title>
    <style>
        /* 所有样式保持不变 */
        body {
            font-family: Arial, sans-serif;
            margin: 0;
            padding: 0;
        }
        .header {
            background-color: #007bff;
            color: white;
            padding: 10px 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .container {
            display: flex;
            height: calc(100vh - 60px);
        }
        .sidebar {
            width: 250px;
            background-color: #f8f9fa;
            border-right: 1px solid #dee2e6;
            padding: 20px;
        }
        .main {
            flex: 1;
            display: flex;
            flex-direction: column;
        }
        .chat-area {
            flex: 1;
            padding: 20px;
            overflow-y: auto;
            background-color: #f8f9fa;
        }
        .input-area {
            padding: 20px;
            border-top: 1px solid #dee2e6;
        }
        .online-users {
            list-style: none;
            padding: 0;
        }
        .online-users li {
            padding: 5px 0;
            border-bottom: 1px solid #eee;
        }
        .user-count {
            font-weight: bold;
            margin-bottom: 10px;
        }

        .message {
            margin: 10px 0;
            padding: 8px 12px;
            border-radius: 8px;
            max-width: 70%;
            word-wrap: break-word;
        }
        .message.self {
            background-color: #dcf8c6;
            margin-left: auto;
            margin-right: 10px;
        }
        .message.other {
            background-color: #ffffff;
            border: 1px solid #e0e0e0;
            margin-left: 10px;
        }
        .message.system {
            background-color: #fff3cd;
            border: 1px solid #ffeaa7;
            text-align: center;
            max-width: 90%;
            margin: 5px auto;
            font-style: italic;
            color: #856404;
        }
        .message-header {
            font-size: 12px;
            color: #666;
            margin-bottom: 4px;
        }
        .message-content {
            font-size: 14px;
        }
        #messageInput {
            width: 75%;
            padding: 12px;
            border: 1px solid #ddd;
            border-radius: 20px;
            margin-right: 10px;
        }
        #sendButton {
            padding: 12px 25px;
            background-color: #007bff;
            color: white;
            border: none;
            border-radius: 20px;
            cursor: pointer;
        }
        #sendButton:hover {
            background-color: #0056b3;
        }
        #sendButton:disabled {
            background-color: #6c757d;
            cursor: not-allowed;
        }
    </style>
</head>
<body>
<%
    // 检查用户是否登录
    String username = (String) session.getAttribute("username");
    if (username == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!-- 使用隐藏字段传递用户名 -->
<input type="hidden" id="hiddenUsername" value="<%= username %>">

<div class="header">
    <h2>在线聊天室</h2>
    <div>
        欢迎, <%= username %>!
        <a href="logout" style="color: white; margin-left: 15px; text-decoration: none;">退出</a>
    </div>
</div>

<div class="container">
    <div class="sidebar">
        <div class="user-count">在线用户 (<span id="onlineCount">0</span>)</div>
        <ul class="online-users" id="onlineUsersList">
            <!-- 在线用户列表动态生成 -->
        </ul>
    </div>

    <div class="main">
        <div class="chat-area" id="chatArea">
            <!-- 聊天消息动态显示 -->
            <div style="text-align: center; color: #666; margin-top: 50px;">
                欢迎来到聊天室！开始聊天吧...
            </div>
        </div>

        <div class="input-area">
            <input type="text" id="messageInput" placeholder="输入消息..." autocomplete="off">
            <button id="sendButton" onclick="sendMessage()">发送</button>
        </div>
    </div>
</div>

<script>
    // 从隐藏字段获取用户名
    let currentUser = document.getElementById('hiddenUsername').value;
    let lastMessageId = null;

    console.log('当前用户:', currentUser);

    // HTML转义函数
    function escapeHtml(unsafe) {
        if (!unsafe) return '';
        return unsafe
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#039;");
    }

    // 页面加载时初始化
    window.onload = function() {
        console.log('页面加载完成，当前用户:', currentUser);
        loadMessageHistory();
        updateOnlineUsers();

        // 开始轮询新消息和在线用户
        setInterval(loadNewMessages, 2000);
        setInterval(updateOnlineUsers, 5000);

        // 焦点在输入框
        document.getElementById('messageInput').focus();
    };

    // 加载消息历史
    function loadMessageHistory() {
        const url = lastMessageId ? 'message?since=' + lastMessageId : 'message';
        console.log('加载消息历史:', url);

        fetch(url)
            .then(response => {
                if (!response.ok) {
                    throw new Error('网络响应不正常: ' + response.status);
                }
                return response.json();
            })
            .then(messages => {
                console.log('收到消息:', messages);
                if (messages && messages.length > 0) {
                    displayMessages(messages);
                    lastMessageId = messages[messages.length - 1].id;
                    scrollToBottom();
                }
            })
            .catch(error => console.error('加载消息失败:', error));
    }

    // 加载新消息
    function loadNewMessages() {
        if (lastMessageId) {
            const url = 'message?since=' + lastMessageId;
            console.log('检查新消息:', url);

            fetch(url)
                .then(response => {
                    if (!response.ok) {
                        throw new Error('网络响应不正常: ' + response.status);
                    }
                    return response.json();
                })
                .then(messages => {
                    if (messages && messages.length > 0) {
                        console.log('收到新消息:', messages);
                        displayMessages(messages);
                        lastMessageId = messages[messages.length - 1].id;
                        scrollToBottom();
                    }
                })
                .catch(error => console.error('加载新消息失败:', error));
        }
    }

    // 显示消息
    function displayMessages(messages) {
        const chatArea = document.getElementById('chatArea');
        console.log('显示消息数量:', messages.length);

        // 如果是第一次加载，清空欢迎信息
        if (!lastMessageId && chatArea.children.length === 1) {
            chatArea.innerHTML = '';
        }

        messages.forEach(message => {
            const messageDiv = document.createElement('div');

            if (message.type === 'system') {
                messageDiv.className = 'message system';
                messageDiv.innerHTML = '<div class="message-content">' + escapeHtml(message.content) + '</div>';
            } else if (message.username === currentUser) {
                messageDiv.className = 'message self';
                messageDiv.innerHTML = '<div class="message-header">我 ' + escapeHtml(message.timestamp) + '</div>' +
                    '<div class="message-content">' + escapeHtml(message.content) + '</div>';
            } else {
                messageDiv.className = 'message other';
                messageDiv.innerHTML = '<div class="message-header">' + escapeHtml(message.username) + ' ' + escapeHtml(message.timestamp) + '</div>' +
                    '<div class="message-content">' + escapeHtml(message.content) + '</div>';
            }

            chatArea.appendChild(messageDiv);
        });
    }

    // 发送消息
    function sendMessage() {
        const messageInput = document.getElementById('messageInput');
        const content = messageInput.value.trim();

        console.log('发送消息:', content);

        if (!content) {
            console.log('消息内容为空');
            return;
        }

        // 禁用发送按钮
        const sendButton = document.getElementById('sendButton');
        sendButton.disabled = true;
        sendButton.textContent = '发送中...';

        // 发送消息到服务器
        fetch('message', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: 'content=' + encodeURIComponent(content)
        })
            .then(response => {
                console.log('响应状态:', response.status);
                if (!response.ok) {
                    throw new Error('网络响应不正常: ' + response.status);
                }
                return response.json();
            })
            .then(result => {
                console.log('发送结果:', result);
                if (result.status === 'success') {
                    messageInput.value = '';
                    // 立即显示自己发送的消息（优化用户体验）
                    displayUserMessage(content);
                    // 稍后从服务器加载确认的消息
                    setTimeout(loadNewMessages, 100);
                } else {
                    alert('发送失败: ' + (result.message || '未知错误'));
                }
            })
            .catch(error => {
                console.error('发送消息失败:', error);
                alert('发送失败，请检查网络连接或控制台错误信息');
            })
            .finally(() => {
                // 重新启用发送按钮
                sendButton.disabled = false;
                sendButton.textContent = '发送';
                messageInput.focus();
            });
    }

    // 立即显示用户发送的消息（优化体验）
    function displayUserMessage(content) {
        const chatArea = document.getElementById('chatArea');
        const messageDiv = document.createElement('div');
        messageDiv.className = 'message self';

        const now = new Date();
        const timeString = now.getHours() + ':' +
            now.getMinutes().toString().padStart(2, '0') + ':' +
            now.getSeconds().toString().padStart(2, '0');

        messageDiv.innerHTML = '<div class="message-header">我 ' + timeString + '</div>' +
            '<div class="message-content">' + escapeHtml(content) + '</div>';

        chatArea.appendChild(messageDiv);
        scrollToBottom();
    }

    // 更新在线用户列表
    function updateOnlineUsers() {
        fetch('onlineUsers')
            .then(response => {
                if (!response.ok) {
                    throw new Error('网络响应不正常: ' + response.status);
                }
                return response.json();
            })
            .then(data => {
                console.log('在线用户数据:', data);
                document.getElementById('onlineCount').textContent = data.count;

                const userList = document.getElementById('onlineUsersList');
                userList.innerHTML = '';

                if (data.users && data.users.length > 0) {
                    data.users.forEach(username => {
                        const li = document.createElement('li');
                        if (username === currentUser) {
                            li.style.fontWeight = 'bold';
                            li.textContent = username + ' (我)';
                        } else {
                            li.textContent = username;
                        }
                        userList.appendChild(li);
                    });
                }
            })
            .catch(error => console.error('更新在线用户失败:', error));
    }

    // 滚动到底部
    function scrollToBottom() {
        const chatArea = document.getElementById('chatArea');
        chatArea.scrollTop = chatArea.scrollHeight;
    }

    // 回车发送消息
    document.getElementById('messageInput').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            sendMessage();
        }
    });
</script>
</body>
</html>