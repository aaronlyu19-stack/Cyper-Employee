package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.dto.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * <pre>
 * 借据日志同步任务领域对象
 * </pre>
 * Created by Claude Code on 2025/12/16.
 */
@Getter
@Setter
@ToString
public class LoanLogSyncTaskDO extends BaseDO {

    /**
     * 借据号
     */
    private String billNo;

    /**
     * 处理状态(INIT-待处理；SUCCESS-处理成功；IGNORE-忽略；FAILED-处理失败；RETRY-待重试)
     */
    private String handleStatus;

    /**
     * 变更流水号
     */
    private String adjustId;

    /**
     * 外部变更序号
     */
    private String shEventId;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 借据变更流水
     */
    private LoanLogDTO loanLog;

    /**
     * 分期变更流水
     */
    private List<TermLogDTO> termLog;

    /**
     * 分期扩展信息变更流水
     */
    private List<TermExtLogDTO> termExtLog;

    /**
     * 分片键(0-9)
     */
    private Integer shardingKey;

    /**
     * 分片总数
     */
    private Integer shardTotal;

    /**
     * 失败原因
     */
    private String failReason;
}
