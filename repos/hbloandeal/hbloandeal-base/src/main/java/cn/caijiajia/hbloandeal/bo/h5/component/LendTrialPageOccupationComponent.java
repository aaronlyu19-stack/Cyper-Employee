package cn.caijiajia.hbloandeal.bo.h5.component;

import cn.caijiajia.hbloandeal.common.bo.H5LendUserUseProfessionBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 借款试算页面职业信息组件
 *
 * @author hh～～
 * @date 2022/2/28 上午11:22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialPageOccupationComponent extends  ComponentBaseInfo {

    private LendTrialPageOccupationComponentInfo componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendTrialPageOccupationComponentInfo{

        private String keyName;

        private List<H5LendUserUseProfessionBo> value;
    }


}
