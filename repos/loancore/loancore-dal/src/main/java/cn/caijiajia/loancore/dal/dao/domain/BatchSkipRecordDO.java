package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;

/**
 * 跑批丢弃记录表
 *
 * @author zfl
 * @date 2024/10/30 18:06
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BatchSkipRecordDO extends BaseDO {

    /**
     * 批量执行id : 记录对应批量正在运行的id，以便restart
     */
    private Long jobExecutionId;
    /**
     * 步骤执行id
     */
    private Long stepExecutionId;
    /**
     * 步骤名称
     */
    private String stepName;
    /**
     * 业务数据id
     */
    private Long jobDataId;
    /**
     * 分片键
     */
    private String shardNum;
    /**
     * 异常数据
     */
    private String bizKey;
    /**
     * 丢弃原因
     */
    private String skipReason;
    /**
     * 重试状态
     */
    private String retryStatus;
}
