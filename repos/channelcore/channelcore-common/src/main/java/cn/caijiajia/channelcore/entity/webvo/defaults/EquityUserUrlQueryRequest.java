package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquityUserUrlQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 224109240112638760L;


    /**
     * 渠道权益订单号
     */
    private String channelEquityOrderNo;


    /**
     * 渠道订单号
     */
    private String channelOrderNo;
}
