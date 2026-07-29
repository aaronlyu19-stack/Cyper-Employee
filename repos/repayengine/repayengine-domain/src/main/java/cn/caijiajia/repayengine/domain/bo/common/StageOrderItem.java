package cn.caijiajia.repayengine.domain.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/12/8
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderItem {
    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 总期数
     */
    private Integer totalNo;

    /**
     * 分期明细
     */
    private List<StagePlanItem> stagePlanItemList;
}
