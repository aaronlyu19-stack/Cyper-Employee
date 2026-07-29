package cn.caijiajia.hbloandeal.lend.resp;

import cn.caijiajia.applycenter.common.constant.QCloudLivingTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author shehong
 * @date 2019/4/17
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NeedFaceIdentifyResp {

    @ApiModelProperty("是否需要人脸识别")
    private Boolean needFaceIdentify;

    @ApiModelProperty("当前需要人脸识别的资金方")
    private String assetId;

    @ApiModelProperty("人脸识别前是否需要半屏弹框")
    private Boolean needHalfScreenPop;

    @ApiModelProperty("引导人脸识别的半屏弹框")
    private HalfScreenPop halfScreenPop;

    @ApiModelProperty("人脸识别失败弹框")
    private FailPop failPop;

    @ApiModelProperty("引导人脸识别的toast提示")
    private String toastContent;

    @ApiModelProperty("腾讯服务分配的appId")
    private String appId;

    @ApiModelProperty("每次人脸身份认证请求的唯一订单号")
    private String orderNo;

    @ApiModelProperty("满足接入要求的32位随机数")
    private String nonce;

    @ApiModelProperty("满足接入要求的40位签名值")
    private String sign;

    @ApiModelProperty("根据姓名与身份证号信息，得到相应的faceId")
    private String faceId;

    @ApiModelProperty("用户姓名")
    private String name;

    @ApiModelProperty("用户身份证号")
    private String idNo;

    @ApiModelProperty("后台api接口版本号")
    private String apiVersion;

    @ApiModelProperty("自定义对比源")
    private String sourceImage;

    @ApiModelProperty("自定义对比源是否为高清图")
    private Boolean isHDImage;

    @ApiModelProperty("活体检测的类型")
    private String compareType;

    @ApiModelProperty("服务类型")
    private QCloudLivingTypeEnum livingType;

    @ApiModelProperty("供应商")
    private String infoSupplier;

    @ApiModelProperty("手机号")
    private String mobile;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FailPop {

        @ApiModelProperty("人脸识别失败弹框话术")
        private String failContent;

        @ApiModelProperty("人脸识别失败弹框左边按钮名称")
        private String failLeftButtonName;

        @ApiModelProperty("人脸识别失败弹框右边按钮名称")
        private String failRightButtonName;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HalfScreenPop {

        @ApiModelProperty("弹框标题")
        private String title;

        @ApiModelProperty("弹框内容")
        private String popContent;

        @ApiModelProperty("弹框图片")
        private String imageUrl;

        @ApiModelProperty("弹框按钮名称")
        private String popButtonName;
    }

}
