package cn.caijiajia.channelcore.difference.aqy.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * faceInfo
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyFaceInfo extends RestFulRequestBody {

    private static final long serialVersionUID = 4953479750469388848L;

    /**
     * 人脸识别-识别分数
     */
    private Integer identifyScore;
    /**
     * 人脸识别-识别结果
     */
    private String identifyResult;
    /**
     * 人脸识别-HACK评分
     */
    private String hackScore;
    /**
     * 人脸识别-供应商
     */
    private String supplier;
    /**
     * 人脸识别-照片
     */
    @NotBlank(message = "人脸识别-照片不能为空")
    private String facePhoto;
}
