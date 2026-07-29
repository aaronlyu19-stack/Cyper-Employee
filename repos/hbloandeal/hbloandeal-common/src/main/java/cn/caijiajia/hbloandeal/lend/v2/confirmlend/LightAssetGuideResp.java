package cn.caijiajia.hbloandeal.lend.v2.confirmlend;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LightAssetGuideResp {
    @ApiModelProperty("借款结果标题")
    private String statusTitle;

    @ApiModelProperty("借款结果描述")
    private String describe;

    @ApiModelProperty("资方名称(中邮或非中邮)")
    private String assetName;

    @ApiModelProperty("资方log")
    private String assetBoLog;

    @ApiModelProperty("引导激活话术")
    private String guideDescribe;

    @ApiModelProperty("展示金额数目")
    private String amount;

    @ApiModelProperty("副引导话术提示")
    private List<String> subtitle;

    @ApiModelProperty("默认是否勾选")
    private Boolean defaultCheck;

    @ApiModelProperty("同意协议的话术")
    private String checkDesc;

    @ApiModelProperty("协议名称")
    private String agreementName;

    @ApiModelProperty("协议内容路径")
    private String agreementUrl;

    @ApiModelProperty("激活按钮描述")
    private String buttonDescribe;

    @ApiModelProperty("激活按钮跳转路径")
    private String buttonUrl;

    @ApiModelProperty("激活按钮跳转路径")
    private String supplementButtonUrl;

    @ApiModelProperty("激活按钮跳转路径")
    private String notSupplementButtonUrl;

    @ApiModelProperty("通知H5,buttonUrl是否是调用接口")
    private Boolean callInterface;
}
