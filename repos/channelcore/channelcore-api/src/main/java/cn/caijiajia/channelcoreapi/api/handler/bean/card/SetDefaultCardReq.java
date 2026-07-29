package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.card.DefaultCardType;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 设置默认卡请求参数
 *
 * @author 黄士民
 * @date 2025/2/11 20:09
 */
@Getter
@Setter
@Accessors(chain = true)
public class SetDefaultCardReq extends BaseReq {

    private static final long serialVersionUID = -857273357503094214L;
    /**
     * 设置默认卡流水号
     */
    @NotBlank(message = "流水号不能为空")
    private String changeDefaultCardSerial;

    /**
     * 授信流水号
     */
    private String channelCreditSerial;

    /**
     * 银行卡
     */
    @NotBlank(message = "银行卡不能为空")
    private String bankCardNo;

    /**
     * 默认卡类型
     */
    @NotBlank(message = "默认卡类型不可为空")
    private DefaultCardType defaultCardType;
}
