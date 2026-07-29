package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 融担渠道代扣结果
 *
 * @author liuchenglong
 * @date 2025-10-10 16:13
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeDeductResultBO extends BaseBO {

    /**
     * 渠道代扣流水号
     */
    private String deductSerial;

    /**
     * 扣款状态，有以下几种取值：
     * <ul>
     *     <li>S：扣款成功</li>
     *     <li>F：扣款失败</li>
     *     <li>P：扣款处理中</li>
     * </ul>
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
