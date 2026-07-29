package cn.caijiajia.channelcoreapi.domain.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 卡通道对象
 *
 * @author: wuqingwu
 * @create: 2025/02/17 18:24
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CardChannelBO {
    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 签约渠道code
     */
    private String thirdPartyChannel;
    /**
     * 签约渠道协议code
     */
    private String thirdPartyContractChannel;
    /**
     * 签约协议号
     */
    private String contractNo;
}
