package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DxmEquityOrderStatusResponse extends DefaultResponseBody {

    /**
     * 度小曼权益订单
     */
    private DxmQueryRightOrderResponse.PrimeOrder primeOrder;

}
