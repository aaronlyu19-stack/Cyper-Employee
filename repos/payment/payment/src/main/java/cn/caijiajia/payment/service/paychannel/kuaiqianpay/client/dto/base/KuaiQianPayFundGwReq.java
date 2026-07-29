package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.base;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-05-21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KuaiQianPayFundGwReq {

    private String authHeader;

    private String content;

    private String properties;
}
