package cn.caijiajia.repayengine.common.msg;

import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * 该消息需要做幂等处理
 *
 * @author houjun
 * @date 2018/12/8 07:32
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class DeductResultMsg extends BaseRepayEngineMsg {

    /**
     * 扣款流水号
     */
    private String deductBillNo;

    /**
     * 成功扣款金额
     */
    private Integer deductAmount;

    /**
     * 一般为以下两种状态：<br />
     * SUCCESS("还款成功"),FAILURE("还款失败")
     */
    private RepayStatus deductStatus;

    /**
     * 支付方式类型
     */
    private PayType payType;

    /**
     * PayType.DEBIT_CARD时有该值
     */
    private String cardId;
}
