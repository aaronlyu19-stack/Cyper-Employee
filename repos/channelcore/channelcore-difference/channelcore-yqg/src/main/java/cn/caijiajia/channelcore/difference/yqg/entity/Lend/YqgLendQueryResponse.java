package cn.caijiajia.channelcore.difference.yqg.entity.Lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2023/5/25 14:32
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqgLendQueryResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -1919643932403471967L;
    /**
     * 订单编号
     */
    @JSONField(name = "order_no")
    private String orderNo;

    /**
     * 订单编号
     */
    @JSONField(name = "status")
    private Integer status;

    /**
     * 订单编号
     */
    @JSONField(name = "update_time")
    private Long updateTime;

    /**
     * 订单编号
     */
    @JSONField(name = "reason")
    private String reason;


}
