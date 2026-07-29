package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * Created by Terry on 2019/9/27.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentMethodInfo {

    @ApiModelProperty("还款方式key")
    private String repaymentMethodKey;

    @ApiModelProperty("还款方式提示")
    private String repaymentMethodNotice;

    @ApiModelProperty("还款方式列表")
    private List<RepaymentMethodDetail> repaymentMethodList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentMethodDetail{

        @ApiModelProperty("标题")
        private String title;
        /**
         * 原始tip
         * 该字段不用于客户端展示，只是用来存储原始的tip，以便缓存后，后续逻辑使用；
         * 因为tips在借款第一步的路由接口使用的是配置的值；
         * 而借款第二步，需要使用原始返回的值，并替换其中参数；
         */
        @ApiModelProperty("原始tip")
        private String originTips;

        @ApiModelProperty("提示信息")
        private String tips;

        @ApiModelProperty("图标")
        private String iconText;

        @ApiModelProperty("还款方式")
        private String repaymentWayType;

        @ApiModelProperty("是否禁用")
        private boolean disabled;

        @ApiModelProperty("是否默认选中")
        private boolean defaultSelected;

        @ApiModelProperty("利率标题")
        private String interestRateTitle;

        @ApiModelProperty("利率描述")
        private String interestRateDesc;

        @ApiModelProperty("提示信息展示位置")
        private String tipsDisplayLocation;
    }
}
