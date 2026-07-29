package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <pre>
 * 参数变更日志DO
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CfgChangeRecordDO extends BaseDO {
    /**
     * 变更流水号
     */
    private String changeNo;
    /**
     * 变更类型
     */
    private String changeType;
    /**
     * 变更时间
     */
    private LocalDateTime changeTime;
    /**
     * 变更状态
     */
    private String status;
    /**
     * 审批工单号
     */
    private String approveNo;
    /**
     * 审批时间
     */
    private LocalDateTime approveTime;
    /**
     * 审批状态
     */
    private String approveStatus;
    /**
     * 审批备注
     */
    private String approveMsg;
    /**
     * 同步config状态
     */
    private String syncConfigStatus;
    /**
     * 变更内容
     */
    private String changeData;
}
