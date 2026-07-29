package cn.caijiajia.fundcore.bo.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LockPlanLogBo {

    //提前结清手续费
    private Integer originalEarlySettleFee;

    private Integer discountedEarlySettleFee;

    //总共减免金额
    private Integer totalAmount;

    private List<ChildLockBo> childLockBoList;

    @Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ChildLockBo {

        private Integer stageNo;

        private String stagePlanNo;

        //提前结清 减免金额
        private Integer amount;
    }
}