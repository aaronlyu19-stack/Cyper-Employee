package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * @author 黄士民
 * @date 2025/2/14 17:55
 */
@Getter
@Setter
@Accessors(chain = true)
public class ChannelUnBindCardReq extends BaseReq {

    private static final long serialVersionUID = -3394810339925846299L;
    /**
     * 解绑卡流水号
     */
    @NotBlank(message = "解绑卡流水号不能为空")
    private String unBindCardSerial;

    /**
     * 授信流水号
     */
    private String channelCreditSerial;

    /**
     * 解绑卡银行卡号
     */
    @NotBlank(message = "银行卡不能为空")
    private String bankCardNo;
}
