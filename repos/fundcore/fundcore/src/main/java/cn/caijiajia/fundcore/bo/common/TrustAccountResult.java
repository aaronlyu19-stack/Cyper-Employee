package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrustAccountResult implements IBaseResult {

    /**
     * 信托专户余额
     */
    private BigDecimal remainAmount;

    /**
     * 未结算余额
     */
    private BigDecimal unSettleAmount;

    /**
     * 成功与否
     */
    private StatusEnum status;

    /**
     * 错误码
     */
    private String retCode;

    /**
     * 错误消息
     */
    private String retMsg;

}
