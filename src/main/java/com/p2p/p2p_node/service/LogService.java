package com.p2p.p2p_node.service;

import com.p2p.p2p_node.config.NodeConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class LogService {

    @Autowired
    private NodeConfig config;

    // logs en mémoire temps réel
    private final List<String> logs = new ArrayList<>();

    //Génère le fichier de log spécifique au node
    private Path getLogFile() {
        return Paths.get("logs-" + config.getPort() + ".txt");
    }

    // Ajouter un log (mémoire + fichier)
    public void add(String message) {
        String log = LocalDateTime.now() + " " + message;

        logs.add(log);

        //  limiter mémoire
        if (logs.size() > 200) {
            logs.remove(0);
        }

        //  fichier spécifique au node
        try {
            Files.writeString(
                    getLogFile(),
                    log + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.out.println("Erreur écriture log fichier");
        }
    }

    // Logs temps réel
    public List<String> getLogs() {
        return logs;
    }


     // Historique COMPLET du node
    public List<String> getHistory() {
        try {
            Path logFile = getLogFile();

            if (!Files.exists(logFile)) {
                return new ArrayList<>();
            }

            return Files.readAllLines(logFile);

        } catch (IOException e) {
            return List.of("Erreur lecture historique");
        }
    }
}