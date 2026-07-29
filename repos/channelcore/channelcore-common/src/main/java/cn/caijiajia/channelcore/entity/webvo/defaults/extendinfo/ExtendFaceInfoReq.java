package cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 人脸活体
 * @author wuxiaoxing
 * @date 2023/2/9 17:25
 */
@Setter
@Getter
public class ExtendFaceInfoReq extends RestFulRequestBody {
    private static final long serialVersionUID = 1814814677710536930L;
    /**
     * 人脸识别-识别分数
     */
    @JSONField(name = "identify_score")
    @ApiModelProperty("人脸识别-识别分数")
    private Integer identifyScore;
    /**
     * 人脸识别-识别结果
     */
    @JSONField(name = "identify_result")
    @ApiModelProperty("人脸识别-识别结果")
    private String identifyResult;
    /**
     * 人脸识别-HACK评分
     */
    @JSONField(name = "hack_score")
    @ApiModelProperty("人脸识别-HACK评分")
    private String hackScore;
    /**
     * 人脸识别-供应商
     */
    @JSONField(name = "supplier")
    @ApiModelProperty("人脸识别-供应商")
    private String supplier;
    /**
     * 人脸识别-照片
     */
    @JSONField(name = "face_photo")
    @ApiModelProperty("人脸识别-照片")
    private String facePhoto;
}
