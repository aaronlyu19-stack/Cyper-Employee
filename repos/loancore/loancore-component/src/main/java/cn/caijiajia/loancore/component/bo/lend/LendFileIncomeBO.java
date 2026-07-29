package cn.caijiajia.loancore.component.bo.lend;

import cn.caijiajia.loancore.common.req.RechargeTerm;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 借款文件入账
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class LendFileIncomeBO {
    /**
     * 用户uid
     */
    @NotNull(message = "用户uid不能为空")
    private String uid;
    /**
     * 放款流水号
     */
    @NotNull(message = "放款流水号不能为空")
    private String exBizOrderId;
    /**
     * 订单号
     */
    @NotBlank(message = "订单号不能为空")
    private String billNo;
    /**
     * 外部平台订单号
     */
    private String outBillNo;
    /**
     * 资方订单号
     */
    private String fundBillNo;
    /**
     * 放款时间
     */
    @NotNull(message = "放款时间不能为空")
    private Date lendDate;
    /**
     * 放款成功时间
     */
    @NotNull(message = "放款成功日期不能为空")
    private Date withdrawDate;
    /**
     * 贷款本金（分）
     */
    @NotNull(message = "贷款本金不能为空")
    private Integer loanPrincipal;
    /**
     * 贷款期数
     */
    @NotNull(message = "贷款期数不能为空")
    private Integer loanTerm;
    /**
     * 借款用途
     */
    private String lendPurpose;
    /**
     * 产品
     */
    @NotBlank(message = "产品不能为空")
    private String productCd;
    /**
     * 风险定价
     */
    @NotNull(message = "客户风险定价不能为空")
    private BigDecimal riskIntRate;
    /**
     * 放款资方
     */
    private String bank;
    /**
     * 放款资金包
     */
    private String assetId;
    /**
     * 渠道
     */
    private String channel;

    /**
     * 回灌还款计划
     */
    @Valid
    @NotNull(message = "回灌还款计划不能为空")
    private List<RechargeTerm> rechargeTermList;

}
