package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Table;
import java.util.Date;

/**
 * <pre>
 * 借据登记表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Table(name = "cls_loan_reg")
public class ClsLoanRegPo extends BasePo {
    /**
     * 机构编号
     */
    private String org;
    /**
     * 贷款登记编号
     */
    private String loanRegId;
    /**
     * 外部业务订单号
     */
    private String exBizOrderId;
    /**
     * 客户编号
     */
    private String custId;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 借款账户编号
     */
    private String loanAcctNo;
    /**
     * 借据编号
     */
    private String billNo;
    /**
     * 订单编号
     */
    private String orderId;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 子产品代码
     */
    private String productSubCd;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 贷款本金
     */
    private int loanPrin;
    /**
     * 放款金额
     */
    private int lendingAmt;
    /**
     * 提款金额
     */
    private int withdrawAmt;
    /**
     * 还款方式
     */
    private String repayMethod;
    /**
     * 行动类型
     */
    private String loanAction;
    /**
     * 行动日期
     */
    private Date actionDate;
    /**
     * 贷款登记状态
     */
    private String loanRegStatus;
    /**
     * 业务日期
     */
    private Date setupDate;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 操作原因
     */
    private String optReason;
    /**
     * 操作备注
     */
    private String optMemo;
    /**
     * 借款卡id
     */
    private String bankCardId;
    /**
     * 渠道
     */
    private String channel;

}
