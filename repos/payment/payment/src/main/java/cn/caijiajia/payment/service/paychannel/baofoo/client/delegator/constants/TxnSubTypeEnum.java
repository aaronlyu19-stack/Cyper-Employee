package cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.constants;

import lombok.Getter;

/**
 * 宝付交易子类
 *
 * @author chencheng 20160902
 */
public enum TxnSubTypeEnum {

    /**
     * 代扣
     */
    WITHHOLD("13"),
    /**
     * 代扣分账
     */
    WITHHOLD_SHARE("25"),
    /**
     * 分账类代扣结果查询
     */
    QUERY_WITHHOLD_SHARE("31"),
    /**
     * 分账结果查询
     */
    QUERY_SHARE("35"),
    ;

    @Getter
    private String value;

    TxnSubTypeEnum(String value) {
        this.value = value;
    }
}
