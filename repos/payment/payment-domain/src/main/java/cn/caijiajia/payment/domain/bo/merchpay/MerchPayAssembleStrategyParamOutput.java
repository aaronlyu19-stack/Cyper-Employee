package cn.caijiajia.payment.domain.bo.merchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MerchPayAssembleStrategyParamOutput {

    /**
     * key：参数名称，value：参数值
     */
    private Map<String, Object> paramMap;

}
