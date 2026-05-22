package com.example.service

import android.util.Log
import com.example.data.Task
import com.example.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder

class McpServer(
    private val repository: TaskRepository,
    private val timerInfoProvider: () -> String, // Returns a summary of current timer state as JSON
    private val onTriggerTimer: () -> Unit      // Trigger/Toggle Pomodoro timer
) {
    private var serverSocket: ServerSocket? = null
    private var isRunning = false
    private val scope = CoroutineScope(Dispatchers.IO)

    fun start(port: Int = 1337) {
        if (isRunning) return
        isRunning = true
        scope.launch {
            try {
                serverSocket = ServerSocket(port)
                Log.d("McpServer", "MCP State Server started on localhost:$port")
                while (isRunning) {
                    val socket = serverSocket?.accept() ?: break
                    handleClient(socket)
                }
            } catch (e: Exception) {
                Log.e("McpServer", "Error in socket listener: ${e.message}")
            }
        }
    }

    fun stop() {
        isRunning = false
        try {
            serverSocket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        serverSocket = null
    }

    private fun handleClient(socket: Socket) {
        scope.launch(Dispatchers.IO) {
            var reader: BufferedReader? = null
            var out: PrintWriter? = null
            try {
                reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                out = PrintWriter(socket.getOutputStream(), true)

                val reqLine = reader.readLine() ?: return@launch
                Log.d("McpServer", "Received HTTP Request: $reqLine")

                val parts = reqLine.split(" ")
                if (parts.size < 2) return@launch
                val method = parts[0]
                val pathAndQuery = parts[1]

                // Parse path and params
                val uriParts = pathAndQuery.split("?")
                val path = uriParts[0]
                val queryParams = if (uriParts.size > 1) {
                    parseQueryString(uriParts[1])
                } else {
                    emptyMap()
                }

                var responseBody = ""
                var status = "200 OK"

                when {
                    path == "/" || path == "/state" -> {
                        // Deliver combined system states
                        val tasks = repository.allTasks.first()
                        val taskJson = tasks.joinToString(",", prefix = "[", postfix = "]") {
                            """{"id":${it.id},"title":"${it.title.replace("\"", "\\\"")}","isCompleted":${it.isCompleted},"category":"${it.category}"}"""
                        }
                        responseBody = """{
                            "status": "online",
                            "mcpReady": true,
                            "timer": ${timerInfoProvider()},
                            "tasks": $taskJson
                        }""".trimIndent()
                    }
                    path == "/add" -> {
                        val title = queryParams["title"] ?: "Quest from Agent"
                        val cat = queryParams["category"] ?: "Agent"
                        val newTask = Task(title = title, category = cat)
                        repository.insert(newTask)
                        responseBody = """{"status": "success", "message": "Task created", "task": {"title":"$title", "category":"$cat"}}"""
                    }
                    path == "/trigger" -> {
                        onTriggerTimer()
                        responseBody = """{"status": "success", "message": "Timer state toggled"}"""
                    }
                    else -> {
                        status = "404 Not Found"
                        responseBody = """{"status": "error", "message": "Route not found. Valid routes: /, /state, /add?title=xxx, /trigger"}"""
                    }
                }

                // Send elegant HTTP response
                out.println("HTTP/1.1 $status")
                out.println("Content-Type: application/json; charset=utf-8")
                out.println("Access-Control-Allow-Origin: *") // Enable browser fetch
                out.println("Content-Length: ${responseBody.toByteArray().size}")
                out.println("Connection: close")
                out.println()
                out.print(responseBody)
                out.flush()

            } catch (e: Exception) {
                Log.e("McpServer", "Failed handling request: ${e.message}")
            } finally {
                try { reader?.close() } catch (e: Exception) {}
                try { out?.close() } catch (e: Exception) {}
                try { socket.close() } catch (e: Exception) {}
            }
        }
    }

    private fun parseQueryString(query: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        try {
            val pairs = query.split("&")
            for (pair in pairs) {
                val idx = pair.indexOf("=")
                if (idx > 0) {
                    val key = URLDecoder.decode(pair.substring(0, idx), "UTF-8")
                    val value = URLDecoder.decode(pair.substring(idx + 1), "UTF-8")
                    result[key] = value
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }
}
