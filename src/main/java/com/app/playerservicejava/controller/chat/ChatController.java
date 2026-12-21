package com.app.playerservicejava.controller.chat;

import com.app.playerservicejava.service.chat.ChatClientService;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.response.Model;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.net.ConnectException;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "v1/chat", produces = { MediaType.APPLICATION_JSON_VALUE })
public class ChatController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatController.class);

    @Autowired
    private ChatClientService chatClientService;

    @PostMapping
    public ResponseEntity<?> chat() {
        try {
            return ResponseEntity.ok(chatClientService.chat());
        } catch (OllamaException exc) {
            if (isConnectionFailure(exc)) {
                return ollamaUnavailable("Ollama chat failed. Ensure tinyllama is pulled and Ollama is running on port 11434.", exc);
            }
            return ollamaUnavailable("Ollama chat failed.", exc);
        }
    }

    @GetMapping("/list-models")
    public ResponseEntity<?> listModels() {
        try {
            List<Model> models = chatClientService.listModels();
            return ResponseEntity.ok(models);
        } catch (OllamaException exc) {
            return ollamaUnavailable("Ollama is unavailable. Start the Ollama container and pull tinyllama.", exc);
        }
    }

    // ollama4j 1.1.x wraps transport errors (e.g. ConnectException) in OllamaException.
    private static boolean isConnectionFailure(Throwable exc) {
        for (Throwable t = exc; t != null; t = t.getCause()) {
            if (t instanceof ConnectException) {
                return true;
            }
        }
        return false;
    }

    private ResponseEntity<Map<String, String>> ollamaUnavailable(String error, Exception exc) {
        LOGGER.error("message={}; exception={}", error, exc.toString());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", error, "detail", String.valueOf(exc.getMessage())));
    }
}
