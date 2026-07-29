package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Table;
import java.util.Date;

/**
 * <pre>
 * 资金支付订单信息表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Table(name = "cls_order_fund")
public class ClsOrderFundPo extends BasePo {
    /**
     * 机构编号
     */
    private String org;
    /**
     * 订单编号
     */
    private String orderId;
    /**
     * 客户编号
     */
    private String custId;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 借款账户编号
     */
    private String loanAcctNo;
    /**
     * 借据编号
     */
    private String billNo;
    /**
     * 账期
     */
    private String stmtNo;
    /**
     * 支付通道
     */
    private String payChannel;
    /**
     * 订单类型
     */
    private String orderType;
    /**
     * 订单金额
     */
    private Integer orderAmt;
    /**
     * 订单状态
     */
    private String orderStatus;
    /**
     * 成交金额
     */
    private int dealAmt;
    /**
     * 成交时间
     */
    private Date dealTime;
    /**
     * 业务日期
     */
    private Date setupDate;
    /**
     * 入账日期
     */
    private Date postDate;
    /**
     * 入账码
     */
    private String postingFlag;
    /**
     * 返回码
     */
    private String respCode;
    /**
     * 返回备注
     */
    private String respMemo;
    /**
     * 原订单编号
     */
    private String origOrderId;
    /**
     * 优惠券信息
     */
    private String coupInfo;
    /**
     * 还款信息
     */
    private String repayInfo;
    /**
     * 外部业务订单号
     */
    private String extBizOrderId;
    /**
     * 外部订单类型
     */
    private String extOrderType;
    /**
     * 锁期供详情
     */
    private String lockTermDetails;

}
