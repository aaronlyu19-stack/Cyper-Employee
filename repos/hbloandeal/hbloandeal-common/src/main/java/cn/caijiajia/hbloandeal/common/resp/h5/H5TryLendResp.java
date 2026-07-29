package cn.caijiajia.hbloandeal.common.resp.h5;

import cn.caijiajia.hbapplycollector.common.vo.SupplementItemVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * h5 借款第一步，trylend返回参数
 *
 * @author hh～～
 * @date 2022/2/22 下午1:53
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5TryLendResp extends H5BaseResp {

    @ApiModelProperty("校验未通过提示话术")
    private String message;

    @ApiModelProperty("准入校验是否通过")
    private Boolean checkPass;

    @ApiModelProperty("弹窗左按钮")
    private Button negativeInfo;

    /**
     * 如果只有一个按钮按钮信息放在右按钮
     */
    @ApiModelProperty("弹窗右按钮")
    private Button positiveInfo;

    /**
     * NEXT_STEP_CONFIRM_TOOLTIP 弹窗，NEXT_STEP_SUPPLEMENT_LIST 补件列表
     */
    @ApiModelProperty("下一步")
    private String nextStep;

    /**
     * 后续如果做补件列表需要填充这个字段数据
     */
    @ApiModelProperty("补件项列表")
    private List<SupplementItemVo.RaiseCreditGroup> loanSupplementList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Button {

        @ApiModelProperty("按钮文案")
        private String text;

        @ApiModelProperty("按钮点击跳转拦截")
        private String url;
    }
}
