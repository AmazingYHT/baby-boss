package com.name.babyBoss.task;

import com.name.babyBoss.service.NamingRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecordCleanupTask {

    private final NamingRecordService namingRecordService;

    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanExpiredRecords() {
        log.info("开始清理过期的取名记录...");
        try {
            namingRecordService.deleteExpiredRecords();
            log.info("清理过期取名记录完成");
        } catch (Exception e) {
            log.error("清理过期取名记录失败", e);
        }
    }
}