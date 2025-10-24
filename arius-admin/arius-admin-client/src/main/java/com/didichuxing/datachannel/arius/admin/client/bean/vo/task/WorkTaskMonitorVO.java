package com.didichuxing.datachannel.arius.admin.client.bean.vo.task;

import com.didichuxing.datachannel.arius.admin.client.bean.vo.BaseVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务实时监控数据VO
 * 
 * @author system
 * @date 2025-10-24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkTaskMonitorVO extends BaseVO {

    /**
     * 序列化版本号
     */
    private static final long serialVersionUID = 1L;

    /**
     * 高优先级任务总数
     */
    private Integer highPriorityTotal;

    /**
     * 高优先级运行中任务数
     */
    private Integer highPriorityRunning;

    /**
     * 高优先级等待中任务数
     */
    private Integer highPriorityWaiting;

    /**
     * 高优先级失败任务数
     */
    private Integer highPriorityFailed;

    /**
     * 中优先级任务总数
     */
    private Integer mediumPriorityTotal;

    /**
     * 中优先级运行中任务数
     */
    private Integer mediumPriorityRunning;

    /**
     * 中优先级等待中任务数
     */
    private Integer mediumPriorityWaiting;

    /**
     * 中优先级失败任务数
     */
    private Integer mediumPriorityFailed;

    /**
     * 低优先级任务总数
     */
    private Integer lowPriorityTotal;

    /**
     * 低优先级运行中任务数
     */
    private Integer lowPriorityRunning;

    /**
     * 低优先级等待中任务数
     */
    private Integer lowPriorityWaiting;

    /**
     * 低优先级失败任务数
     */
    private Integer lowPriorityFailed;

    /**
     * 总任务数
     */
    private Integer totalTasks;

    /**
     * 总运行中任务数
     */
    private Integer totalRunning;

    /**
     * 总等待中任务数
     */
    private Integer totalWaiting;

    /**
     * 总失败任务数
     */
    private Integer totalFailed;

    /**
     * 统计时间戳
     */
    private Long timestamp;
}
