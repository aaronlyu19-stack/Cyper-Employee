package cn.caijiajia.hbloandeal.lend.req;

import cn.caijiajia.applycenter.common.constant.QCloudLivingTypeEnum;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

/**
 * 人脸识别提交请求参数
 * @author shehong
 * @date 2019/4/17
 */

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FaceIdentifyReq {

    @NotBlank
    @ApiModelProperty("商汤图片")
    private List<String> queryImages;

    @NotBlank
    @ApiModelProperty("商汤加密数据")
    private String livenessData;

    @NotBlank
    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("摄像模式")
    private String cameraMode;

    @NotBlank
    @ApiModelProperty("人脸识别的资方")
    private String assetId;

    @NotBlank
    @ApiModelProperty("供应商")
    private String infoSupplier;

    @ApiModelProperty("是否需要客户端提交SDK结果")
    private String sign;

    @ApiModelProperty("是否需要客户端提交SDK结果")
    private String liveRate;

    @ApiModelProperty("人脸对比分数")
    private String similarity;

    @ApiModelProperty("faceId")
    private String faceId;

    @ApiModelProperty("orderNo")
    private String orderNo;

    @ApiModelProperty("人脸数据")
    private String userImageString;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("服务类型")
    private QCloudLivingTypeEnum livingType;

    @ApiModelProperty("信息采集事件")
    private String event;

    @ApiModelProperty("信息采correlationId")
    private String correlationId;

    /**
     * 信息采集traceid
     */
    @JSONField(name = "traceid")
    private String traceId;

    @ApiModelProperty("数字签名")
    private String protobufSign;
}
