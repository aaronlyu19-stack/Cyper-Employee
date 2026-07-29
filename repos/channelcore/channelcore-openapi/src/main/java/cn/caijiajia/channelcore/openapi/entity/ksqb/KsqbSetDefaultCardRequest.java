package cn.caijiajia.channelcore.openapi.entity.ksqb;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * 默认卡设置
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KsqbSetDefaultCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -6356307129789506905L;

    /**
     * 授信申请单号
     */
    private String applyNo;

    /**
     * 银行卡号
     */
    private String bankCardNo;

    /**
     * 银行卡id
     */
    private String bankCardId;

    /**
     * 渠道
     */
    private String channel;


}
