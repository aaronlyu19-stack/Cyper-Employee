package cn.caijiajia.accountingoperation.bo.recreate;

import cn.caijiajia.loan.common.Coupon;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author yuyizhao
 */
@Setter
@Getter
public class RecreateUploadOrderBo {
    /***客户姓名 ***/
    private String name;
    /*** 客户UID***/
    private String uid;
    /***期数 ***/
    private Integer dockingTotalStage;

    /*** 资金订单状态 ***/
    private String dockingOrderStatus;
    /*** 核心订单状态***/
    private String orderStatus;
    /*** 路由放款结果***/
    private String lendStatus;
    /*** 路由放款资方***/
    private String bank;

    /***本金 使用loan的金额（资金的金额字段有歧义）***/
    private Integer dockingTotalPrinciple;

    /*** 业务类型***/
    private String businessType;
    /*** 账户号***/
    private String accountNo;

    /*** 客户IRR定价 ***/
    private BigDecimal irr;
    /***借款费率 ****/
    private BigDecimal feeRate;
    /**
     * loan订单生产时间
     */
    private Date loanOrderCreatedAt;
    /**
     * 优惠券
     */
    private Coupon coupon;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 产品
     */
    private String product;
    /**
     * 借款卡
     */
    private String lendCardId;
}
