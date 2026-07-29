package cn.caijiajia.channelcore.components.domain.file;

import lombok.Getter;
import lombok.Setter;

/**
 * 小贷无担保还款计划对账文件
 *
 * @author wangtaotao
 * @date 2025/01/21
 */
@Getter
@Setter
public class HBUnsecuredRepayPlanFile extends FileInfo {

    /**
     * 借据号
     */
    private String billNo;

    /**
     * 期数
     */
    private String termNo;

    /**
     * 分期状态
     */
    private String termStatus;

    /**
     * 结清时间
     */
    private String paidOutTime;

    /**
     * 实结金额
     */
    private String paidAmount;

    /**
     * 实结本金
     */
    private String paidPrincipal;

    /**
     * 实结利息
     */
    private String paidInterest;

    /**
     * 资方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;
}