package com.p2p.p2p_node.service;

import com.p2p.p2p_node.config.NodeConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class FileService {

    @Autowired
    private NodeConfig config;

    @Autowired
    private LogService logService;

    // Sauvegarde fichier + réplication
    public void saveFile(String filename, byte[] data, boolean isReplication) {
        try {
            Path path = Path.of(config.getStorage(), filename);

            //  Créer dossier si inexistant
            Files.createDirectories(path.getParent());

            //  Sauvegarde
            Files.write(path, data);

            logService.add(" [LOCAL] Fichier sauvegardé : " + filename);

            //  Réplication si nécessaire
            if (!isReplication) {
                logService.add(" [REPLICATION] Début réplication : " + filename);
                replicateFile(filename, data);
            } else {
                logService.add(" [REPLICATION] Fichier reçu : " + filename);
            }

        } catch (IOException e) {
            logService.add(" [ERROR] Erreur sauvegarde : " + filename);
            throw new RuntimeException(e);
        }
    }

    // Recherche fichier (local + réseau)
    public byte[] getFile(String filename, boolean isSearchRequest) {
        try {
            Path path = Path.of(config.getStorage(), filename);

            //   Vérifier localement
            if (Files.exists(path)) {
                logService.add(" [LOCAL] Lecture : " + filename);
                return Files.readAllBytes(path);
            }

            //  STOP la recherche pour éviter une boucle infinie
            if (isSearchRequest) {
                logService.add(" [SEARCH] Stop propagation : " + filename);
                throw new RuntimeException("FILE_NOT_FOUND");
            }

            // Recherche réseau avec timeout
            RestTemplate restTemplate = createRestTemplate();

            if (config.getPeers() == null || config.getPeers().isEmpty()) {
                logService.add(" [SEARCH] Aucun peer configuré");
                throw new RuntimeException("Aucun peer");
            }

            for (String peer : config.getPeers()) {
                try {
                    String url = peer + "/files/" + filename;

                    logService.add(" [SEARCH] Recherche chez : " + peer);

                    HttpHeaders headers = new HttpHeaders();
                    headers.add("X-SEARCH", "true");

                    HttpEntity<Void> entity = new HttpEntity<>(headers);

                    ResponseEntity<byte[]> response =
                            restTemplate.exchange(url, HttpMethod.GET, entity, byte[].class);

                    if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {

                        logService.add(" [NETWORK] Reçu depuis : " + peer);

                        saveFile(filename, response.getBody(), true);

                        return response.getBody();
                    }

                } catch (Exception e) {
                    logService.add(" [NETWORK] " + peer + " indisponible ou fichier absent");
                }
            }

            logService.add(" [ERROR] Introuvable réseau : " + filename);
            throw new RuntimeException("Fichier introuvable");

        } catch (IOException e) {
            logService.add(" [ERROR] Lecture échouée : " + filename);
            throw new RuntimeException(e);
        }
    }
    // Réplication vers les autres nodes
    private void replicateFile(String filename, byte[] data) {

        RestTemplate restTemplate = createRestTemplate();

        List<String> peers = config.getPeers();

        if (peers == null || peers.isEmpty()) {
            logService.add(" [REPLICATION] Aucun peer configuré");
            return;
        }

        //  Mélanger la liste pour garder l’effet aléatoire
        List<String> shuffledPeers = new java.util.ArrayList<>(peers);
        java.util.Collections.shuffle(shuffledPeers);

        boolean success = false;

        for (String peer : shuffledPeers) {
            try {
                String url = peer + "/files/" + filename;

                logService.add(" [NETWORK] Tentative vers : " + peer);

                HttpHeaders headers = new HttpHeaders();
                headers.add("X-REPLICATION", "true");

                HttpEntity<byte[]> request = new HttpEntity<>(data, headers);

                restTemplate.postForEntity(url, request, String.class);

                logService.add(" [REPLICATION] Succès vers : " + peer);

                success = true;
                break; // on s’arrête dès que ça marche

            } catch (Exception e) {
                logService.add(" [ERROR] Échec vers : " + peer);
            }
        }

        if (!success) {
            logService.add(" [ERROR] Aucun node disponible pour la réplication");
        }
    }
    // Lister fichiers locaux
    public List<String> listLocalFiles() {
        try {
            Path dir = Path.of(config.getStorage());

            if (!Files.exists(dir)) return List.of();

            try (var stream = Files.list(dir)) {
                return stream
                        .map(path -> path.getFileName().toString())
                        .toList();
            }

        } catch (IOException e) {
            logService.add(" [ERROR] Impossible de lister fichiers");
            return List.of();
        }
    }

    // RestTemplate avec timeout
    private RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000); // 2 sec
        factory.setReadTimeout(2000);

        return new RestTemplate(factory);
    }
}