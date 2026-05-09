package com.p2p.p2p_node.controller;
import com.p2p.p2p_node.config.NodeConfig;
import com.p2p.p2p_node.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

@Controller
public class ViewController {
    @Autowired
    private NodeConfig config;
    // Injection du service de logs
    @Autowired
    private LogService logService;

    // Permet d’arrêter le node
    @Autowired
    private ConfigurableApplicationContext context;

    //  Page principale
    @GetMapping("/")
    public String home() {
        return "index";
    }

    //  Récupération des logs
    @GetMapping("/logs")
    @ResponseBody
    public List<String> logs() {
        return logService.getLogs();
    }

    // arret du node
    @PostMapping("/shutdown")
    @ResponseBody
    public void shutdown() {
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                context.close();
            } catch (Exception ignored) {}
        }).start();
    }
    // récupérer les infos du node
    @GetMapping("/info")
    @ResponseBody
    public Map<String, Object> info() {
        Map<String, Object> map = new HashMap<>();
        map.put("storage", config.getStorage());
        map.put("peers", config.getPeers());
        return map;
    }

}