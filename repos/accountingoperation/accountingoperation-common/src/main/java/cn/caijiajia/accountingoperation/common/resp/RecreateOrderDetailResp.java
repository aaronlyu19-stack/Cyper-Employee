package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.bo.RecreateOrderDetailBo;
import lombok.*;

import java.util.List;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2020/03/17 10:38
 */

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RecreateOrderDetailResp {

    private List<OrderDetail> orderDetailList;


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderDetail {

        private String dockingOrderNo;

        private String loanOrderNo;

        private String assetId;

        private Integer principle;

        private String loanOrderStatus;

        private String dockingOrderStatus;

        private String dealWithStatus;

        private String orderSnapshotNo;

        private String loanNewOrderNo;

    }
}
