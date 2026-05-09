package com.p2p.p2p_node.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "node")
public class NodeConfig {

    private String storage;
    private List<String> peers;

    //  récupère automatiquement le port du node
    @Value("${server.port}")
    private String port;

    //  GETTERS et SETTERS

    public String getStorage() {
        return storage;
    }

    public void setStorage(String storage) {
        this.storage = storage;
    }

    public List<String> getPeers() {
        return peers;
    }

    public void setPeers(List<String> peers) {
        this.peers = peers;
    }

    public String getPort() {
        return port;
    }
}