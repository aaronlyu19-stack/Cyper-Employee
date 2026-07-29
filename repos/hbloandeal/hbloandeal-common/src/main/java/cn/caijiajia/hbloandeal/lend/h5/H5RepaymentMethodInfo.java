package cn.caijiajia.hbloandeal.lend.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class H5RepaymentMethodInfo {

    @ApiModelProperty("还款方式列表")
    List<RepayWayInfo> repayWayInfoList;

    @ApiModelProperty("还款方式key,例：怎么还")
    private String showKey;

    @ApiModelProperty("还款方式value,例：每月等额")
    private String showValue;

    @ApiModelProperty("还款方式下方的描述")
    private String showDesc;

    @ApiModelProperty("角标")
    private String tag;

    @ApiModelProperty("灵活还款版本")
    private Integer freeRepayVersion;

    @ApiModelProperty("字体突出")
    private boolean periodFontProminence;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public  static class RepayWayInfo {

        @ApiModelProperty("还款方式标题,例：随借随还")
        private String rePayWayTitle;

        @ApiModelProperty("还款方式描述,例：开启后可以提交还款，按照日XXXX")
        private String rePayWayDesc;

        @ApiModelProperty("是否勾选")
        private boolean selected;

        @ApiModelProperty("还款方式code,例：ANY_REPAY、PLAN_REPAY")
        private String rePayWayCode;

        @ApiModelProperty("是否可用，true不可用，false可用")
        private boolean disabled;

        @ApiModelProperty("还款方式副标题 ：灵活还款上线后新样式字段")
        private String rePayWaySubTitle;

        @ApiModelProperty("灵活二期: 利率描述")
        private String rateDesc;

        @ApiModelProperty("灵活二期: 标签")
        private String tag;
    }
}
