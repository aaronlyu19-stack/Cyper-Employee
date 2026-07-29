package cn.caijiajia.loancore.loancorebatch.context;

import cn.caijiajia.loancore.common.type.TaskStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.List;

/**
 * 账务log入账任务上下文
 * @author wangzhicheng
 **/
@Getter
@Setter
public class LoanLogIncomeContext {
    /**
     * 批次大小
     */
    private Integer batchSize = 1000;
    /**
     * 状态列表
     */
    private List<String> statusList = Arrays.asList(
            TaskStatus.INIT.name(),
            TaskStatus.RETRY.name(),
            TaskStatus.FAILED.name()
    );

    /**
     * 等待时间
     */
    private Integer waitTime = 5;
}
