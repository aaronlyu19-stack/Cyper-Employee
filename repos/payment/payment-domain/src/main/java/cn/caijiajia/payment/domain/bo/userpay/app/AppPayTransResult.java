package cn.caijiajia.payment.domain.bo.userpay.app;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LiLinZhi
 * @date 2017-12-26 下午6:13
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppPayTransResult {

    private Integer code;

    private String message;

    private TransResultStatus transResultStatus;

    private String thirdPartySerial;

    /**
     * 微信openId
     */
    private String weChatOpenId;

}
