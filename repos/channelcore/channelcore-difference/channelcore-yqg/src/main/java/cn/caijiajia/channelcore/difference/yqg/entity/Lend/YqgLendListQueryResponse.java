package cn.caijiajia.channelcore.difference.yqg.entity.Lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * 放款成功订单列表查询响应
 *
 * @author wuxiaoxing
 * @date 2023/5/25 14:32
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqgLendListQueryResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -3344129965340910559L;
    /**
     * 订单编号
     */
    @JSONField(name = "order_no")
    private String orderNo;
    /**
     * 机构订单编号
     */
    @JSONField(name = "agency_order_no")
    private String agencyOrderNo;

    /**
     * 借款期数
     */
    @JSONField(name = "term")
    private Integer term;

    /**
     * 借款金额
     */
    @JSONField(name = "amount")
    private Integer amount;

}
