package com.taskplatform.job;

import com.taskplatform.service.PointsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 积分相关定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PointsJob {
    
    private final PointsService pointsService;
    
    /**
     * 每小时检查需要发送解冻提醒的任务
     */
    @Scheduled(cron = "0 0 * * * ?") // 每小时执行一次
    public void sendUnfreezeRemind() {
        log.info("开始执行解冻提醒任务");
        pointsService.sendUnfreezeRemind();
        log.info("解冻提醒任务执行完成");
    }
    
    /**
     * 每小时检查需要自动解冻的任务（任务结束后立即解冻）
     */
    @Scheduled(cron = "0 5 * * * ?") // 每小时过5分执行
    public void autoUnfreezePoints() {
        log.info("开始执行自动解冻任务");
        pointsService.autoUnfreezePoints();
        log.info("自动解冻任务执行完成");
    }
}