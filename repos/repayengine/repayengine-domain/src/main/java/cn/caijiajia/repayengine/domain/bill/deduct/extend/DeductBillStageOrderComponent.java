package cn.caijiajia.repayengine.domain.bill.deduct.extend;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/12/18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductBillStageOrderComponent {

    private String stageOrderNo;

    private List<StagePlanInfo> stagePlanList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanInfo {

        private String stagePlanNo;

        private Integer stageNo;

        private List<ComponentInfo> componentInfoList;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComponentInfo {

        /**
         * 成分
         */
        private ComponentsEnum componentsEnum;

        /**
         * 金额
         */
        private Integer amount;
    }

}
