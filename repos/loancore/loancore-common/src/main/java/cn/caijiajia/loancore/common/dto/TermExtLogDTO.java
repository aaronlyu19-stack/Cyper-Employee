package cn.caijiajia.loancore.common.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 借据分期扩展变更日志
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class TermExtLogDTO {
    /**
     * 用户id
     */
    private String uid;

    /**
     * 借据编号
     */
    private String billNo;

    /**
     * 借据期供编号
     */
    private String termId;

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
