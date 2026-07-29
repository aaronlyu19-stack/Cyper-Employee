package cn.caijiajia.payment.domain.bo.userpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

/**
 * 代扣预定提交结果
 *
 * @date 2021-08-31 10:27
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreUserPayResultBo {

    /**
     * app 支付时请求参数
     */
    private Map<String, String> appRequestParamMap;

}
