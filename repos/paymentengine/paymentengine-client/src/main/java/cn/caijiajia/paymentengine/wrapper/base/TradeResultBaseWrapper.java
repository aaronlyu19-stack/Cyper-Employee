package cn.caijiajia.paymentengine.wrapper.base;

import cn.caijiajia.paymentengine.common.enums.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @description 交易结果
 *  后续涉及到交易类的外部接口，交易结果都需要转换成此 wrapper 以屏蔽 paymentengine 下游不同交易服务的差异
 *
 * @date 2021-10-22
 */
@Setter
@Getter
public class TradeResultBaseWrapper {

    /**
     * 关单结果
     */
    private TransResultStatus transResultStatus;

    /**
     * code
     */
    private String code;

    /**
     * 描述
     */
    private String message;

}
