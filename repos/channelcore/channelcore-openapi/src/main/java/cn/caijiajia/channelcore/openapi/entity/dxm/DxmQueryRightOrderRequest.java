package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DxmQueryRightOrderRequest extends RestFulRequestBody {

    /**
     * 外部用户id
     */
    private String userId;

    /**
     * dxm 权益订单 ID
     */
    private String primeOrderId;

    /**
     * 机构权益订单 ID
     */
    private String instPrimeOrderId;


}
