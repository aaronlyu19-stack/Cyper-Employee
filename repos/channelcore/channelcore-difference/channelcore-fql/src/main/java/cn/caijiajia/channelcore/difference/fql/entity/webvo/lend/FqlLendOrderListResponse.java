package cn.caijiajia.channelcore.difference.fql.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:13
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlLendOrderListResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -3326560623237013998L;
    /**
     * 用户所有的借钱订单数
     */
    private Integer total;

    /**
     * 分页页码
     */
    private Integer page;

    /**
     * 每页订单数
     */
    private Integer pageSize;

    /**
     * 订单列表
     */
    private List<OrderInfo> orderList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderInfo implements Serializable {

        private static final long serialVersionUID = 2379694532687628361L;
        /**
         * 订单状态
         */
        private Integer orderState;

        /**
         * 分期乐订单id
         */
        private String fqlOrderId;

        /**
         * 合作方订单id
         */
        private String partnerOrderId;

        /**
         * 借钱金额(本金)
         */
        private Double capitalAmount;

        /**
         * 月供
         */
        private Double monPay;

        /**
         * 分期数
         */
        private Integer fqNum;

        /**
         * 下单时间
         */
        private String createOrderTime;
    }

}
