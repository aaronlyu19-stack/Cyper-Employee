package cn.caijiajia.payment.domain.bo.common.wechat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class WechatBaseParam {
    /**
     * 商户号区分证书用，与微信入参无关
     */
    private String merchantId;
}
