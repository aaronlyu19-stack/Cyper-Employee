package cn.caijiajia.channelcore.components.domain.loan;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 借据分期扩展变更日志
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Getter
@Setter
@ToString
public class TermExtLogBO {

    /**
     * 渠道uid
     */
    private String channelUid;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 渠道借据号
     */
    private String channelOrderNo;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 期数
     */
    private Integer termNo;

    /**
     * 调整类型
     */
    private String adjustType;

    /**
     * 调整ID
     */
    private String adjustId;

    /**
     * 关联ID
     */
    private String logUnionId;

    /**
     * 原始应还担保费-切点以内
     */
    private Integer origSchdGuarFeeIn;

    /**
     * 原始应还担保费-切点以外
     */
    private Integer origSchdGuarFeeOut;

    /**
     * 应还担保费-切点以内-前值
     */
    private Integer preSchdTotalGuarFeeIn;

    /**
     * 应还担保费-切点以内-后值
     */
    private Integer postSchdTotalGuarFeeIn;

    /**
     * 应还担保费-切点以外-前值
     */
    private Integer preSchdTotalGuarFeeOut;

    /**
     * 应还担保费-切点以外-后值
     */
    private Integer postSchdTotalGuarFeeOut;

    /**
     * 优惠担保费-切点以内-前值
     */
    private Integer preCoupGuarFeeIn;

    /**
     * 优惠担保费-切点以内-后值
     */
    private Integer postCoupGuarFeeIn;

    /**
     * 优惠担保费-切点以外-前值
     */
    private Integer preCoupGuarFeeOut;

    /**
     * 优惠担保费-切点以外-后值
     */
    private Integer postCoupGuarFeeOut;

    /**
     * 未还担保费-切点以内-前值
     */
    private Integer preUnpaidGuarFeeIn;

    /**
     * 未还担保费-切点以内-后值
     */
    private Integer postUnpaidGuarFeeIn;

    /**
     * 未还担保费-切点以外-前值
     */
    private Integer preUnpaidGuarFeeOut;

    /**
     * 未还担保费-切点以外-后值
     */
    private Integer postUnpaidGuarFeeOut;
}
