package com.enterprise.agent.support;

/**
 * 测试环境条件判断。
 */
public final class DockerConditions {

    private DockerConditions() {
    }

    public static boolean isDockerAvailable() {
        try {
            Process process = new ProcessBuilder("docker", "info")
                    .redirectErrorStream(true)
                    .start();
            return process.waitFor() == 0;
        } catch (Exception ex) {
            return false;
        }
    }
}
