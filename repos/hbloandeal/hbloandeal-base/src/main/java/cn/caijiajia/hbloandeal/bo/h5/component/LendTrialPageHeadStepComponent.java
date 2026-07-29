package cn.caijiajia.hbloandeal.bo.h5.component;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 借款试算页头部步骤组件
 *
 * @author hh～～
 * @date 2022/2/25 下午6:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialPageHeadStepComponent extends ComponentBaseInfo {

    private LendTrialPageHeadStepComponentData componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendTrialPageHeadStepComponentData {
        /**
         * 步骤信息
         */
        private List<String> stepInfo;

        /**
         * 当前步骤
         */
        private String currentStep;
    }

}
