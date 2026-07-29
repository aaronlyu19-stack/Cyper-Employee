package cn.caijiajia.payment.domain.bo.common.event;

import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 构建支付宝app支付event参数
 *
 * @date 2021-09-22 10:55
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueryAccountElectronicBillInfoEventInput {

    public static final int DEFAULT_TASK_EXE_COUNT_LIMIT_CONST = 1;
    public static final int DEFAULT_TASK_FAIL_RETRY_EXE_COUNT_LIMIT = 4;

    /**
     * payment_trans.orderNo
     */
    @NotBlank(message = "taskNo")
    private String taskNo;

    @NotNull(message = "taskTypeEnum")
    private TaskTypeEnum taskTypeEnum;

    /**
     * task 执行次数限制
     */
    private int taskFailRetryExeCountLimit = 4;

    /**
     * task 执行次数限制
     */
    private int taskExeCountLimit = 1;

    /**
     * event 执行时间，延迟多长
     */
    private int nextHandleTimeDelayTimeSeconds = 60;

    public int getTaskExeCountLimitValue() {
        return this.getTaskExeCountLimit() > 0 ? this.getTaskExeCountLimit() : DEFAULT_TASK_EXE_COUNT_LIMIT_CONST;
    }

    public int getTaskFailRetryExeCountLimitValue() {
        return this.getTaskFailRetryExeCountLimit() > 0 ? this.getTaskFailRetryExeCountLimit() : DEFAULT_TASK_FAIL_RETRY_EXE_COUNT_LIMIT;
    }
}
