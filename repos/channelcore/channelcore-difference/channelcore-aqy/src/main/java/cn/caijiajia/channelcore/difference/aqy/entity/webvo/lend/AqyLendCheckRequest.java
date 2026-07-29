package cn.caijiajia.channelcore.difference.aqy.entity.webvo.lend;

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
public class AqyLendCheckRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -1334548484377288075L;
    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;

}
