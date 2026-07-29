package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DxmQueryPayResultRequest extends RestFulRequestBody {

    /**
     * 外部用户id
     */
    private String userId;

    /**
     * 机构权益订单 ID
     */
    private String instPrimeOrderId;

    /**
     * dxm 支付/退款流水号
     */
    private String fundOrderId;
    /**
     * 机构侧  支付/退款流水号
     */
    private String instPayNo;


}
