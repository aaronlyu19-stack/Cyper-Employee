package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:12
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxLendQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1547946153470775990L;
    /**
     * 用户 ID
     * 智信引擎分配的合作方用户 ID
     */
    @NotBlank(message = "用户ID必填")
    private String userId;

    /**
     * 申请单号
     * 同入参 申请单号
     */
    @NotBlank(message = "申请单号必填")
    private String loanApplyNo;
}
