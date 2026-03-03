package com.entralinked.web.service;

import com.entralinked.web.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Service
public class EntralikedInstanceService {

    @Value("${entralinked.instances-dir:/opt/entralinked-instances}")
    private String instancesDir;

    private final Map<Long, Process> runningInstances = new HashMap<>();

    public void startInstance(User user) throws Exception {
        File userDir = new File(instancesDir, "user_" + user.getId());
        if (!userDir.exists()) {
            userDir.mkdirs();
        }

        // Create config.json for user
        File configFile = new File(userDir, "config.json");
        String configJson = String.format(
            "{\"hostName\":\"local\",\"dnsAddress\":null,\"clearPlayerDreamInfoOnWake\":true," +
            "\"allowOverwritingPlayerDreamInfo\":false,\"allowPlayerGameVersionMismatch\":false," +
            "\"allowWfcRegistrationThroughLogin\":true}",
            user.getDnsAddress()
        );
        
        java.nio.file.Files.write(configFile.toPath(), configJson.getBytes());

        // Start Entralinked instance
        ProcessBuilder pb = new ProcessBuilder(
            "java",
            "-Xmx512m",
            "-jar", "/opt/entralinked/build/libs/entralinked.jar",
            "--dns", user.getDnsAddress()
        );

        pb.directory(userDir);
        pb.redirectErrorStream(true);
        
        Process process = pb.start();
        runningInstances.put(user.getId(), process);

        // Log output
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[User " + user.getUsername() + "] " + line);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void stopInstance(Long userId) {
        Process process = runningInstances.get(userId);
        if (process != null && process.isAlive()) {
            process.destroy();
            runningInstances.remove(userId);
        }
    }

    public boolean isInstanceRunning(Long userId) {
        Process process = runningInstances.get(userId);
        return process != null && process.isAlive();
    }

    public void stopAllInstances() {
        runningInstances.forEach((userId, process) -> {
            if (process != null && process.isAlive()) {
                process.destroy();
            }
        });
        runningInstances.clear();
    }
}
