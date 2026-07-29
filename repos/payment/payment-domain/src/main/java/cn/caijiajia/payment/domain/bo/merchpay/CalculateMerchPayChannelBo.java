package cn.caijiajia.payment.domain.bo.merchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @description 计算代付可用渠道请求
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CalculateMerchPayChannelBo {

    /**
     * 业务 code
     */
    private String bizCode;

    private String uid;

}
