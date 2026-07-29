package cn.caijiajia.hbloandeal.bo.h5.component;

import cn.caijiajia.hbloandeal.common.resp.h5.H5TryLendResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 补件信息组件
 *
 * @author hh～～
 * @date 2022/3/24 7:01 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreLendPageSupplementItemComponent extends ComponentBaseInfo {

    private SupplementItemComponent componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SupplementItemComponent {

        @ApiModelProperty("补件提示信息")
        private String supplementMessage;

        @ApiModelProperty("补件弹窗左按钮")
        private H5TryLendResp.Button supplementNegativeInfo;

        /**
         * 如果只有一个按钮按钮信息放在右按钮
         */
        @ApiModelProperty("补件弹窗右按钮")
        private H5TryLendResp.Button supplementPositiveInfo;
    }
}
