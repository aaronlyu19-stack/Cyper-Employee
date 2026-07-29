package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("人脸识别信息")
public class FaceInfoReq {

    /**
     * 人脸识别-识别分数
     */
    @ApiModelProperty("人脸比对分数")
    private String identifyScore;

    /**
     * 人脸识别-识别结果
     */
    @ApiModelProperty(" 人脸识别-识别结果")
    private String identifyResult;

    /**
     * 人脸识别-HACK评分
     */
    @ApiModelProperty("人脸识别-HACK评分")
    private String hackScore;

    /**
     * 人脸识别视频
     */
    @ApiModelProperty(" 人脸识别视频")
    private FaceVideoReq faceVideoBO;

    /**
     * 人脸和身份证照片比对分数
     */
    @ApiModelProperty("人脸和身份证照片比对分数")
    private String faceIdScore;

    /**
     * 人脸识别-原始数据
     */
    @ApiModelProperty("人脸识别-原始数据")
    private String livenessData;

    /**
     * 照片 -大头照
     */
    @ApiModelProperty("照片 -大头照")
    private ImageInfoReq facePhoto;

    /**
     * 照片1
     */
    @ApiModelProperty("照片1")

    private ImageInfoReq photo1;

    /**
     * 照片2
     */
    @ApiModelProperty("照片2")
    private ImageInfoReq photo2;

    /**
     * 照片3
     */
    @ApiModelProperty("照片3")
    private ImageInfoReq photo3;

    /**
     * 照片4
     */
    @ApiModelProperty(" 照片4")
    private ImageInfoReq photo4;

    /**
     * 摄像头模式
     */
    @ApiModelProperty("摄像头模式")

    private String cameraMode;

    @ApiModelProperty("人脸识别运营商")
    private String supplier;

}
