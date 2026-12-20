package mx.redcerebro.jarvis

import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig

// A fresh, bounded session per request. No network or tools are configured.
object DeviceBackend {
    @JvmStatic fun available(): Boolean = true
    @JvmStatic fun generate(path: String, instruction: String, prompt: String): String {
        val config = EngineConfig(modelPath = path, backend = Backend.CPU(threadCount = 2),
            maxNumTokens = 1024, cacheDir = ":nocache")
        Engine(config).use { engine ->
            engine.initialize()
            val conversationConfig = ConversationConfig(
                systemInstruction = Contents.of(instruction),
                automaticToolCalling = false, maxOutputToken = 384)
            engine.createConversation(conversationConfig).use { conversation ->
                return conversation.sendMessage(prompt).toString()
            }
        }
    }
}
