package cn.caijiajia.hbloandeal.common.resp.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * h5借款试算返回
 *
 * @author hh～～
 * @date 2022/2/23 下午5:49
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendTrialResp extends H5BaseResp {

    @ApiModelProperty("资金方")
    private String bank;

    @ApiModelProperty("资产方")
    private String assetId;

    @ApiModelProperty("页面组件信息")
    private List<ComponentInfo> componentList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ComponentInfo {

        @ApiModelProperty("组件类型")
        private String componentType;

        @ApiModelProperty("组件名称，组件唯一标识")
        private String componentKey;

        @ApiModelProperty("组件业务相关数据")
        private Map componentData;

    }

}
