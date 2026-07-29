package cn.caijiajia.channelcore.difference.aqy.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 授信结果查询请求
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyQueryCreditRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -4251117190208934207L;

    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;
    /**
     * 申请请求流水号
     */
    @NotBlank(message = "申请请求流水号不能为空")
    private String applyNo;
}
