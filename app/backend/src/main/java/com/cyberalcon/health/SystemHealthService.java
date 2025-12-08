package com.cyberalcon.health;

import org.springframework.stereotype.Service;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.util.HashMap;
import java.util.Map;

@Service
public class SystemHealthService {

    public Map<String, Object> getDiskSpaceStatus() {
        File root = new File("/");

        Map<String, Object> disk = new HashMap<>();
        disk.put("total", root.getTotalSpace());
        disk.put("free", root.getFreeSpace());
        disk.put("usable", root.getUsableSpace());

        return disk;
    }

    public Map<String, Object> getMemoryStatus() {
        long free = Runtime.getRuntime().freeMemory();
        long total = Runtime.getRuntime().totalMemory();
        long max = Runtime.getRuntime().maxMemory();

        Map<String, Object> memory = new HashMap<>();
        memory.put("free", free);
        memory.put("total", total);
        memory.put("max", max);

        return memory;
    }

    public Map<String, Object> getCpuStatus() {
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

        Map<String, Object> cpu = new HashMap<>();
        cpu.put("cores", osBean.getAvailableProcessors());
        cpu.put("systemLoadAvg", osBean.getSystemLoadAverage());

        return cpu;
    }
}
