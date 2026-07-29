package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/2/18
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "首页主要信息")
public class MainPageInfo {
    /**
     * 还款信息
     */
    @ApiModelProperty("repayInfo")
    private RepayInfo repayInfo;

    /**
     * 账户卡片
     */
    @ApiModelProperty("cardList")
    private List<Card> cardList;

    /**
     * 额度信息
     */
    @ApiModelProperty("limitInfo")
    private LimitInfo limitInfo;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "额度信息")
    public static class LimitInfo {

        /**
         * 标题信息
         */
        @ApiModelProperty("primaryInfo")
        private String primaryInfo;

        /**
         * 副标题信息
         */
        @ApiModelProperty("secondaryInfo")
        private String secondaryInfo;
    }


    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "卡片信息")
    public static class Card {

        /**
         * 标题信息
         */
        @ApiModelProperty("primaryInfo")
        private String primaryInfo;

        /**
         * 副标题信息
         */
        @ApiModelProperty("secondaryInfo")
        private String secondaryInfo;

        /**
         * 内容
         */
        @ApiModelProperty("content")
        private String content;

        /**
         * 图标路径
         */
        @ApiModelProperty("imageUrl")
        private String imageUrl;

        /**
         * 按钮话术
         */
        @ApiModelProperty("buttonName")
        private String buttonName;

        /**
         * 按钮跳转链接
         */
        @ApiModelProperty("buttonUrl")
        private String buttonUrl;

        /**
         * 是否内部跳转链接
         */
        @ApiModelProperty("innerUrlBool")
        private Boolean innerUrlBool;

        /**
         * 是否弹框
         */
        @ApiModelProperty("promptBoxBool")
        private Boolean promptBoxBool;
    }


    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "还款信息")
    public static class RepayInfo {

        /**
         * 按钮话术
         */
        @ApiModelProperty("buttonName")
        private String buttonName;

        /**
         * 跳转路径
         */
        @ApiModelProperty("buttonUrl")
        private String buttonUrl;

        /**
         * 是否逾期
         */
        @ApiModelProperty("exceedStatus")
        private boolean exceedStatus;
    }
}
