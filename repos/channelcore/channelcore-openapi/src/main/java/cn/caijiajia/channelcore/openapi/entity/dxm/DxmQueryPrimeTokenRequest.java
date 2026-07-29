package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;


/**
 * 用户行权前，获取用户 token，用于身份验证请求
 * @author lianting
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmQueryPrimeTokenRequest extends RestFulRequestBody {

    /**
     * 外部用户id
     */
    private String userId;

    /**
     * dxm 权益订单 ID
     */
    private String InstPrimeOrderId;

    /**
     * 权益产品 ID
     */
    private String primeProductId;


}
