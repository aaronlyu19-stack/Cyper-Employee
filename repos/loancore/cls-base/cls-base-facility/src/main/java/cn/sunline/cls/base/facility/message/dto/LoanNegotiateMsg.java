package cn.sunline.cls.base.facility.message.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * <pre>
 * 订单协商还款消息体
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/10/24
 */
@Getter
@Setter
public class LoanNegotiateMsg implements Serializable {

    private static final long serialVersionUID = 4079101987375997007L;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 协商还款时间
     */
    private String negotiateDate;
    /**
     * 协商还款金额
     */
    private Integer negotiateAmount;
    /**
     * 协商还款期数
     */
    private Integer negotiateStage;
    /**
     * 状态
     */
    private String status;
    /**
     * 失效时间
     */
    private String invalidDate;
    /**
     * 描述
     */
    private String desc;
}
