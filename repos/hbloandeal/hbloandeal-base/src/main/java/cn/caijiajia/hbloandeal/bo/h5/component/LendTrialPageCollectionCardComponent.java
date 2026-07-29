package cn.caijiajia.hbloandeal.bo.h5.component;

import cn.caijiajia.hbloandeal.bo.h5.H5LendTrialPageInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 借款试算页面收款卡组件
 *
 * @author hh～～
 * @date 2022/2/28 上午11:11
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialPageCollectionCardComponent extends ComponentBaseInfo {

    private LendTrialPageCollectionCardComponentInfo componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendTrialPageCollectionCardComponentInfo {

        private String keyName;

        private List<H5LendTrialPageInfoBo.DebitCardInfo> value;

    }

}
