package cn.caijiajia.hbloandeal.bo.h5.component;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 借款试算页总利息组件
 *
 * @author hh～～
 * @date 2022/2/28 上午11:07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialPageTotalRatioComponent extends ComponentBaseInfo {

    private LendTrialPageTotalRatioComponentInfo componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendTrialPageTotalRatioComponentInfo{

        private String keyName;

        private Integer value;

    }

}
