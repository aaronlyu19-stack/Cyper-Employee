package cn.caijiajia.hbloandeal.bo.h5.component;

import cn.caijiajia.hbloandeal.common.bo.H5LendUserUseProfessionBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 借款试算页面 消费用途组件信息
 *
 * @author hh～～
 * @date 2022/2/28 上午11:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialPageConsumeUseComponent extends ComponentBaseInfo {

    private LendTrialPageConsumeUseComponentInfo componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendTrialPageConsumeUseComponentInfo{

        private String keyName;

        private List<H5LendUserUseProfessionBo> value;
    }

}
