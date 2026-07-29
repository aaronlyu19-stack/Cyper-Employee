package cn.sunline.cls.base.facility.message.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * <pre>
 * 订单结清消息体
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/10/24
 */
@Getter
@Setter
public class LoanSettleMsg implements Serializable {

    private static final long serialVersionUID = -8683733590669543364L;

    /**
     * 用户id
     */
    private String uid;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 总期数
     */
    private Integer stage;
    /**
     * 总本金
     */
    private Integer principal;
    /**
     * 产品
     */
    private String productCd;
    /**
     * 产品组
     */
    private String productGroupCd;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 放款银行
     */
    private String bank;
    /**
     * 放款资方
     */
    private String assetId;
    /**
     * 结清时间
     */
    private String paidOutTime;
    /**
     * 提前结清减免金额
     */
    private Integer earlySettleReduceAmount;
    /**
     * 可冲销金额
     * 优惠利息（coupInt）+优惠担保费（coupGuarFee）+分期已返现总金额（rebatedAmt）
     */
    private Integer reversAbleAmount;
}
