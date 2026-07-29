package cn.caijiajia.channelcore.openapi.entity.hello;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 卡验码
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
public class HelloCardSignRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -4532682472124342254L;

    /**
     * 哈啰用户唯一标识
     */
    private String openId;

    /**
     *下单检测流水号
     */
    private String checkId;

    /**
     *短信验证码
     */
    private String smsCode;


}
