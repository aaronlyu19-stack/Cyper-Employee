package cn.caijiajia.loancore.component.bo.lend;

import cn.caijiajia.loancore.common.type.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;


/**
 * <pre>
 * 提货提款请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Getter
@Setter
@ToString
public class WithdrawBO {

    /**
     * 放款入账流水号
     */
    private String exBizOrderId;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 客户号
     */
    private String customerNo;
    /**
     * 借据号
     */
    private String billNo;
    /**
     * 借款时间
     */
    private Date lendDate;
    /**
     * 放款成功日期
     */
    private Date withdrawDate;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 贷款产品代码
     */
    private String productCd;
    /**
     * 借款卡ID
     */
    private String bankCardId;
    /**
     * 贷款期数
     */
    private Integer loanTerm;
    /**
     * 放款金额
     */
    private Integer withdrawAmt;
    /**
     * 外部订单类型
     */
    private String extOrderType;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 还款方式
     */
    private String repayMethod;
    /**
     * 首期还款日
     */
    private Date firstTermDueDate;
    /**
     * 客户风险定价(从pricing获取)
     */
    private BigDecimal riskIntRate;
    /**
     * 订单利率(通过核心接口获取最终定价)
     * todo 去掉
     */
    private BigDecimal interestRate;
    /**
     * 担保公司
     */
    private String guaranteeCompany;
    /**
     * 子担保公司
     */
    private String subGuaranteeCompany;
    /**
     * 借款用途
     */
    private String lendPurpose;
    /**
     * 是否为联合贷款
     */
    private Indicator jointLoan;
    /**
     * 是否是灵活还款
     */
    private Indicator freeRepay;
    /**
     * 放款周期
     */
    private Integer cycleIntervalValue;

}
