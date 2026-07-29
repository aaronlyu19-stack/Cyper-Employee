package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponentData;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;


/**
 *借款整合区配置信息
 *
 * @author gyk
 * @date 2023-06-15
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OtherLendAreaConfig {

    @ApiModelProperty("整合区子配置列表")
    private List<LendLayoutComponentData.ChildrenComponent> childrenComponentList;

    @ApiModelProperty("当默认子配置为借款利率时-具体默认配置信息")
    private LendRateDefaultShow lendRateDefaultShow;

    @ApiModelProperty("整合区标题")
    private String title;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LendRateDefaultShow{

        // 默认展示放款资方
        private boolean bankRate;

        // 默认展示年化利率
        private boolean yearRate;

        // 默认展示日利率
        private boolean dayRate;
    }
}
