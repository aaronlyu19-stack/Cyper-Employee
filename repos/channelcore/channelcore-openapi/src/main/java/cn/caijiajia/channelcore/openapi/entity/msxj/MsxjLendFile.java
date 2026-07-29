package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * <pre>
 * 马上消费借据文件
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/6/6
 */
@Getter
@Setter
public class MsxjLendFile extends FileInfo {

    /**
     * 合作方编码
     */
    private String partnerCode = "DC_HB";
    /**
     * 用户标识
     */
    private String uniqueId;
    /**
     * 申请单号
     */
    private String applyNo;
    /**
     * 提现流水号
     */
    private String loanNo;
    /**
     * 放款日期
     */
    private String loanDate;
    /**
     * 到账时间
     */
    private String receiptedTime;
    /**
     * 放款金额
     */
    private BigDecimal loanAmt;
    /**
     * 利率
     */
    private BigDecimal loanRate;
    /**
     * 借据状态
     */
    private String loanStatus;
    /**
     * 总期数
     */
    private Integer loanTerm;
    /**
     * 当前期次
     */
    private Integer currentTerm;
    /**
     * 剩余期次
     */
    private Integer remainTerm;
    /**
     * 剩余未还本金
     */
    private BigDecimal remainPrincipal;
    /**
     * 剩余未还总金额
     */
    private BigDecimal remainTotalAmt;
    /**
     * 已还本金
     */
    private BigDecimal repaidPrincipal;
    /**
     * 已还利息
     */
    private BigDecimal repaidInterest;
    /**
     * 已还罚息
     */
    private BigDecimal repaidFine;
    /**
     * 已还服务费
     */
    private BigDecimal repaidSvcFee;
    /**
     * 已还提现手续费
     */
    private BigDecimal repaidCashFee;
    /**
     * 已还提前结清手续费
     */
    private BigDecimal repaidAdvanceSvcFee;
    /**
     * 已还保费
     */
    private BigDecimal repaidInsuFee;
    /**
     * 已还其他费用
     */
    private BigDecimal repaidOtherFee;
    /**
     * 逾期本金
     */
    private BigDecimal overduePrincipal;
    /**
     * 逾期总欠款
     */
    private BigDecimal overdueTotalAmt;
    /**
     * 催收逾期天数
     */
    private Integer cpd;
    /**
     * 逾期天数MAX(current_dpd)
     */
    private Integer dpd;
    /**
     * 当前待还金额
     */
    private BigDecimal unpaidAmt;
    /**
     * 结清日期
     */
    private String clearDate;
    /**
     * 当前还款日
     * yyyy-MM-dd
     */
    private String repayDate;

    /**
     * 当前宽限日
     * yyyy-MM-dd
     */
    private String graceDate;

    private String fundOrgCode;

    private String fundOrgName;

}
