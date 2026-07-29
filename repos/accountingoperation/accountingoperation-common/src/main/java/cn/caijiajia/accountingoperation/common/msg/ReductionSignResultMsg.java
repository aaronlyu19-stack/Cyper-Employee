package cn.caijiajia.accountingoperation.common.msg;

import lombok.*;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/27 15:33
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ReductionSignResultMsg {
    /**
     * 客户唯一标识Uid
     */
    private String uid;

    /**
     * AO侧减免工单号
     */
    private String workOrderNo;

    /**
     *赋强公证签署结果：SUCCESS-成功，FAIL-失败
     */
    private String signStatus;

    private List<OrderInfo> orderInfos;

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    @Builder
    public static class OrderInfo {
        /**
         * 订单号
         */
        private String orderNo;

        /**
         * 签署日期: yyyy-MM-dd
         */
        private String signDate;

    }

}
