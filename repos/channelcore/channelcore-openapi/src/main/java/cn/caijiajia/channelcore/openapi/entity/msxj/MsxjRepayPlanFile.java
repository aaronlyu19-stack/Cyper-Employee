package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.config.service.file.vo.FileInfo;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * <pre>
 * 马上消费还款计划文件
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/6/6
 */
@Getter
@Setter
public class MsxjRepayPlanFile extends FileInfo {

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
     * 还款计划变更type
     * 0 正常（利息增加、还款等）;1 展期;2 缩期;3 其他并账场景
     */
    private Integer changeType = 0;
    /**
     * 提现流水号
     */
    private String loanNo;
    /**
     * 总期次
     */
    private Integer totalTerm;
    /**
     * 期次
     */
    private Integer term;
    /**
     * 当期状态
     * 001 已出账（未还清）;002 已还清;003 未出账;;004 逾期;005 部分还款
     */
    private String status = "001";
    /**
     * 当期开始时间
     * yyyy-MM-dd
     */
    private String startDate;
    /**
     * 当期截止时间
     * yyyy-MM-dd
     */
    private String endDate;
    /**
     * 当期还款日
     * yyyy-MM-dd
     */
    private String repayDate;
    /**
     * 当期总还款额
     */
    private BigDecimal termTotalAmt;
    /**
     * 当期总剩余应还
     */
    private BigDecimal remainTotalAmt;
    /**
     * 当期本金
     */
    private BigDecimal termCapital;
    /**
     * 当期应还剩余本金
     */
    private BigDecimal remainCapital;
    /**
     * 当期利息
     */
    private BigDecimal termInterest;
    /**
     * 剩余应还利息
     */
    private BigDecimal remainInterest;
    /**
     * 当期服务费
     */
    private BigDecimal termSvcFee;
    /**
     * 剩余应还服务费
     */
    private BigDecimal remainSvcFee;
    /**
     * 当期手续费
     */
    private BigDecimal termCashFee;
    /**
     * 剩余应还提现手续费
     */
    private BigDecimal remainCashFee;
    /**
     * 当期保费
     */
    private BigDecimal termInsuFee;
    /**
     * 剩余应还保费
     */
    private BigDecimal remainInsuFee;
    /**
     * 提前结清手续费
     */
    private BigDecimal settleFee;
    /**
     * 剩余提前结清手续费
     */
    private BigDecimal remainSettleFee;
    /**
     * 总罚息
     */
    private BigDecimal repayPenaltyInt;
    /**
     * 剩余罚息
     */
    private BigDecimal remainPenaltyInt;
    /**
     * 当期其他费用
     */
    private BigDecimal termOtherFee;
    /**
     * 剩余其他费用
     */
    private BigDecimal remainOtherFee;
    /**
     * 每期历史逾期天数（ever_dpd）
     */
    private int dpd;
    /**
     * 结清日期
     * yyyy-MM-dd
     */
    private String clearDate;
    /**
     * 账单日
     * yyyy-MM-dd
     */
    private String stmtDate;
    /**
     * 宽限日
     * yyyy-MM-dd
     */
    private String graceDate;

}
