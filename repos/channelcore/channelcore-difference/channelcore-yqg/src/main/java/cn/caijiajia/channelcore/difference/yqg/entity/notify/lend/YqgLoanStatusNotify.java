package cn.caijiajia.channelcore.difference.yqg.entity.notify.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2023/5/25 18:11
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqgLoanStatusNotify extends RestFulResponseBody {

    private static final long serialVersionUID = 6996508453245341594L;
    /**
     * 订单编号
     */
    @JSONField(name = "order_no")
    private String orderNo;

    /**
     * 订单状态
     */
    @JSONField(name = "status")
    private Integer status;

    /**
     * 订单状态变更时间
     */
    @JSONField(name = "update_time")
    private Long updateTime;

    /**
     * 订单状态变更原因
     */
    @JSONField(name = "reason")
    private String reason;

}
