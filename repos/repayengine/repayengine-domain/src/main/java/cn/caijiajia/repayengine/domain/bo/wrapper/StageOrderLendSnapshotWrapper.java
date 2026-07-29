package cn.caijiajia.repayengine.domain.bo.wrapper;

import lombok.*;

import java.util.List;

/**
 * @description: 借款成功时订单信息详情
 * @author: wuqingwu
 * @create: 2022/03/10 14:04
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderLendSnapshotWrapper {

    private String orderNo;
    private List<StagePlanLendSnapshotWrapper> stagePlanLendSnapshotWrapperList;


}
