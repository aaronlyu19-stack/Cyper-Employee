package cn.caijiajia.fundcore.bo.reconciliation;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

/**
 * @author wangyue
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReconDiffLogBo {

    private Integer id;

    /**
     * 借据号/合同号
     */
    private String loanReceiptNo;

    /**
     * 还呗订单号
     */
    private String stageOrderNo;

    /**
     * 期次
     */
    private Integer stageNo;

    /**
     * 对资结算日/对账日期
     */
    private String fundRepaidTime;

    /**
     * 还呗金额
     */
    private Integer actualAmount;

    /**
     * 对资状态
     */
    private String fundStatus;

    /**
     * 代偿标记  false-未代偿 true-代偿
     */
    private Boolean isMargin;

    /**
     * 回购标记
     */
    private String fundPreStatus;

    /**
     * 资方结算日
     */
    private String orderDate;

    /**
     * 资方金额
     */
    private Integer transAmount;

    /**
     * 资方结清状态
     */
    private String transStatus;

    /**
     * 工单号
     */
    private String ticketNo;

    /**
     * 差异处理状态 0-待处理 1-处理中 2-已处理
     */
    private String diffProcessStatus;

    /**
     * 创建时间
     */
    private String createAt;

    /**
     * 更新时间
     */
    private String updateAt;

    /**
     * 资方结清方式  REPAY  MARGIN
     */
    private String tradeType;

}
