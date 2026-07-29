package cn.caijiajia.payment.domain.bo.merchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MerchPayAssembleStrategyParamInput {

    /**
     * 用户信息
     */
    private MerchPayUserInfo merchPayUserInfo;

    /**
     * 交易信息
     */
    private MerchPayTransInfo merchPayTransInfo;

    /**
     * 收款信息
     */
    private MerchPayPayeeInfo merchPayPayeeInfo;

}
