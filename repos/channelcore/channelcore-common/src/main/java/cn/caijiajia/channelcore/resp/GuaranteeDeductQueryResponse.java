package cn.caijiajia.channelcore.resp;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * @author liuchenglong
 * @date 2025-10-10 16:04
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeDeductQueryResponse extends BaseChannelcoreapiResp {
    /**
     * 渠道代扣流水号
     */
    private String deductSerial;

    /**
     * 扣款状态，S：扣款成功；F：扣款失败；P：扣款处理中
     */
    private String deductStatus;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 扣款提交总金额，单位为分。
     */
    private Integer deductAmount;

    /**
     * 扣款成功金额，单位为分。记录该笔扣款中成功扣款的具体金额。
     */
    private Integer deductSuccessAmount;
}
