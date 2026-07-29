package cn.caijiajia.channelcore.difference.vivo.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author xun.wang
 * @description QueryCardsRequest
 * @date 2020/7/17 2:29 下午
 */
@Data
public class VivoQueryCardsRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009212121L;
    @NotBlank(message = "用户id不能为空")
    private String openId;

    private String cardNo;

}
