package cn.caijiajia.channelcore.difference.fql.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @description: 授信结果查询
 * @author: xiajiyun
 * @createDate: 2023-03-29 4:43 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlQueryCreditRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -5870213676504760298L;
    /**
     * 用户ID
     */
    @NotBlank(message = "用户id不能为空")
    private String openId;
    /**
     * 合作方授信流水号
     */
    private String creditFlowId;
}
