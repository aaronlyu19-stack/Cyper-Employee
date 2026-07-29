package cn.caijiajia.payment.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created by qmac on 18/4/10.
 */
@Getter
@AllArgsConstructor
public enum  BaofooContractPayEnum {

    /**
     * baofooContractPayEnum
     */
    PRE_BIND_CARD("预绑卡","01", true),
    CONFIRM_BIND_CARD("确认绑卡", "02", true),
    QUERY_PAY_RESULT("支付查询", "07", false),
    DIRECT_PAY("直接支付类交易", "08", true),
    QUERY_CONTRACT_NO("绑定结果查询", "03", true),

    DIRECT_PAY_SHARE("协议支付分账直接支付类", "18", true),
    QUERY_PAY_RESULT_FOR_SHARE("协议支付分账订单查询类交易", "19", false),
    ;


    private String desc;

    private String code;

    /**
     * 是否需要数字信封
     */
    private boolean needDigitalEnvelop;
}
