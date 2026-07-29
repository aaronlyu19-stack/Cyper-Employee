package cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 360数科智信授信查询请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxQueryCreditLimitRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -2651793373098699899L;
    /**
     * 用户
     */
    @NotBlank(message = "用户不能为空")
    private String userId;
    /**
     * 申请单号
     */
    @NotBlank(message = "申请单号不能为空")
    private String creditApplyNo;
    /**
     * 合作方申请单号
     */
    @NotBlank(message = "合作方申请单号")
    private String partnerCreditNo;

}
