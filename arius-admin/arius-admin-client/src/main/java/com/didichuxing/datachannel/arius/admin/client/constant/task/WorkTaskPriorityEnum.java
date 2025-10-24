package com.didichuxing.datachannel.arius.admin.client.constant.task;

/**
 * 任务优先级枚举
 * 
 * @author system
 * @date 2025-10-24
 */
public enum WorkTaskPriorityEnum {
    /**高优先级*/
    HIGH(1, "高"),
    
    /**中优先级*/
    MEDIUM(2, "中"),
    
    /**低优先级*/
    LOW(3, "低"),
    
    /**未知*/
    UNKNOWN(-1, "unknown");

    WorkTaskPriorityEnum(Integer priority, String message) {
        this.priority = priority;
        this.message = message;
    }

    private Integer priority;

    private String  message;

    public Integer getPriority() {
        return priority;
    }

    public String getMessage() {
        return message;
    }

    public static WorkTaskPriorityEnum valueOfPriority(Integer priority) {
        if (priority == null) {
            return WorkTaskPriorityEnum.UNKNOWN;
        }
        for (WorkTaskPriorityEnum priorityEnum : WorkTaskPriorityEnum.values()) {
            if (priority.equals(priorityEnum.getPriority())) {
                return priorityEnum;
            }
        }

        return WorkTaskPriorityEnum.UNKNOWN;
    }
}
