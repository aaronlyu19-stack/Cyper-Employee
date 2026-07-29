package cn.caijiajia.channelcore.openapi.entity.ksqb;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * 银行卡查询
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KsqbQueryCardRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -8589981135863888173L;

    /**
     * 授信申请单号
     */
    private String applyNo;

    /**
     * 渠道
     */
    private String channel;

}
