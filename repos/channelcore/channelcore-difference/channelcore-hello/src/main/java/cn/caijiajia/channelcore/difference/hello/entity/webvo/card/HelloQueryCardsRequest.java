package cn.caijiajia.channelcore.difference.hello.entity.webvo.card;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

/**
 * @author xun.wang
 * @description QueryCardsRequest
 * @date 2020/7/17 2:29 下午
 */
@Data
public class HelloQueryCardsRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563622L;
    @NotBlank(message = "用户id不能为空")
    private String openId;

}
