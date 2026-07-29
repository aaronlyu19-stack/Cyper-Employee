package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmRightRecommendRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 556167380123549086L;
    /**
     * 外部用户id
     */
    private String userId;

    /**
     * 身份证号
     */
    private String idCardNo;

    /**
     * 授信申请单号
     */
    private String applyNo;


}
