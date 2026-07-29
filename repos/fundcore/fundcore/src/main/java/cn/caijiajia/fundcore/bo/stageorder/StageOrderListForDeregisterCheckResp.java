package cn.caijiajia.fundcore.bo.stageorder;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liangboran
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderListForDeregisterCheckResp {
    /**
     * 用户id
     */
    private String uid;

    /**
     * 阻碍注销的订单列表
     */
    private List<BlockingStageOrder> blockingStageOrders;

    /**
     * 阻碍注销的订单信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BlockingStageOrder {
        /**
         * 订单号
         */
        private String stageOrderNo;

        /**
         * 资方
         */
        private String fund;

        /**
         * 资金包
         */
        private String assetId;

        /**
         * 还呗订单状态
         */
        private String hbStatus;

        /**
         * 剩余待还金额总和
         * 单位：分
         * 在途订单此字段为null
         */
        private Integer remainAmount;
    }
}
