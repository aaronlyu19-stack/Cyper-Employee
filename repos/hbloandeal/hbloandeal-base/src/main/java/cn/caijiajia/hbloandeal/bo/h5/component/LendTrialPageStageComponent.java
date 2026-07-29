package cn.caijiajia.hbloandeal.bo.h5.component;

import cn.caijiajia.hbloandeal.bo.h5.H5LendTrialPageInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;


/**
 * 借款试算页期数组件
 *
 * @author hh～～
 * @date 2022/2/28 上午10:35
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialPageStageComponent extends ComponentBaseInfo {

    private LendTrialPageStageComponentInfo componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendTrialPageStageComponentInfo {
        private String keyName;

        private String selectedRepayWay;

        private Map<String, List<H5LendTrialPageInfoBo.StagInfo>> stageInfo;

    }
}
