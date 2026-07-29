package cn.caijiajia.channelcore.components.domain.repay;

import cn.caijiajia.channelcore.enums.repay.DeductWay;
import cn.caijiajia.channelcore.enums.repay.PayChannel;
import cn.caijiajia.channelcore.enums.repay.PayType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * <pre>
 * 扣款单业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
@Getter
@Setter
@ToString
public class DeductBillBO {

    /**
     * 扣款流水号
     */
    private String deductBillNo;

    /**
     * 扣款渠道
     */
    private PayChannel payChannel;

    /**
     * 支付方式
     */
    private PayType payType;

    /**
     * 支付工具号
     */
    private String payInstrumentNo;

    /**
     * 扣款金额
     */
    private Integer deductAmount;

    /**
     * 扣款顺序号
     */
    private Integer deductSeqNo;

    /**
     * 扣款商户号
     */
    private String deductMerchantNo;

    /**
     * 支付渠道,三方支付时不能为空
     */
    private String deductChannel;

    /**
     * 扣款成功时间
     */
    private Date deductSuccessTime;

    /**
     * 扣款方式
     */
    private DeductWay deductWayEnum;
}
