package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.userinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongQueryUserInfoRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -699936097872645414L;

    private String userId;

    @NotBlank(message = "申请单号不能为空")
    private String applyNo;

    @NotBlank(message = "身份证号不能为空")
    private String certNo;

    @NotBlank(message = "联系电话不能为空")
    private String userTel;

    /**申请时间 */
    private String applyTime;

    /**产品 ID */
    private String productId;

}
