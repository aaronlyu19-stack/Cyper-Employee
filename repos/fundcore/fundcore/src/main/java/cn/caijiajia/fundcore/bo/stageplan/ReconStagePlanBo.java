package cn.caijiajia.fundcore.bo.stageplan;

import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 用于资方期供计划
 *
 * @author 胡彪
 * @date 2020-04-15
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ReconStagePlanBo {
    /**
     * 还款期号
     */
    private Integer stageNo;

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 还款日期
     */
    private Date repayDate;

    /**
     * 实际还款日期
     */
    private Date realRepayDate;

    /**
     * 本金
     */
    private Integer principal;

    /**
     * 利息
     */
    private Integer interest;

    /**
     * 罚息
     */
    private Integer damageFee;

    /**
     * 总金额
     */
    private Integer totalAmount;

    /**
     * 资方
     */
    private String fund;


    /**
     * 借据号
     */
    private String loanNo;


    /**
     * 当期实还总金额
     */
    private Integer realAmount;

    /**
     * 当期剩余应还金额
     */
    private Integer oweAmount;

    /**
     * 当期的贷款状态
     */
    private BankPlanStatusEnum  currentStatus;

    /**
     * 是否理赔
     */
    private Boolean isClaim;
    /**
     * 理赔日期
     */
    private Date claimDate;

    /**
     * 应还的成分
     */
    private List<BankStagePlanBo.BalanceItem> components;

    /**
     * 已还的成分
     */
    private List<BankStagePlanBo.BalanceItem> realComponents;
}
