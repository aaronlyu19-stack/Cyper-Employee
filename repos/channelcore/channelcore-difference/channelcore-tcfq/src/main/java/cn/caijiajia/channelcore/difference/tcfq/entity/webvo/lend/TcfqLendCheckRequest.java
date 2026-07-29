package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 借款校验-请求参数对象
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqLendCheckRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 9085330574654376948L;

    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;

}
