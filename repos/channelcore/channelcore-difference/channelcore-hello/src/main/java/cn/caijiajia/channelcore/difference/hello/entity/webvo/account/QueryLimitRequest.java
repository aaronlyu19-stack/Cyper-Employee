package cn.caijiajia.channelcore.difference.hello.entity.webvo.account;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

/**
 * @author xun.wang
 * @description QueryCreditRequest
 * @date 2020/7/17 3:12 下午
 */
@Data
public class QueryLimitRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1253948126009563627L;


    @NotBlank(message = "用户id不能为空")
    private String userId;

}
