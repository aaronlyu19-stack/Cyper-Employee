package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * 资料状态查询
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MsxjMaterialQueryRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -512615300218222499L;
    /**
     * 传入的申请单号
     */
    private String applyNo;
    /**
     * 资金方申请编号
     */
    private String partnerApplyNo;
    /**
     * 用户标识
     */
    private String uniqueId;


}
