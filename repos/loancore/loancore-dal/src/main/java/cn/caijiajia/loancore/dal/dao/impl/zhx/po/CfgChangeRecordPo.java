package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * <pre>
 * 配置变更记录
 * </pre>
 * Created by wangtaotao on 2024/8/19.
 */
@Getter
@Setter
@ToString
@Table(name = "cfg_change_record")
public class CfgChangeRecordPo extends BasePo {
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
