package cn.caijiajia.hbloandeal.bo.h5.component;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 借款试算页放宽机构组件
 *
 * @author hh～～
 * @date 2022/2/28 上午11:15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialPageLendOrganizationComponent extends ComponentBaseInfo {

    private LendTrialPageLendOrganizationComponentInfo componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendTrialPageLendOrganizationComponentInfo{

        private String keyName;

        private String value;
    }


}
