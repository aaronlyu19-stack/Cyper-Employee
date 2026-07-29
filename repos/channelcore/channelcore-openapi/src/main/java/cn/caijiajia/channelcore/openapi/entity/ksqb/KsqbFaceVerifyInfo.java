package cn.caijiajia.channelcore.openapi.entity.ksqb;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.math.BigDecimal;

/**
 * 人脸信息
 * @author wuxiaoxing
 * @date 2024/5/11 18:30
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KsqbFaceVerifyInfo {
    /**
     * 人脸分数
     */
    @JSONField(name = "face_score")
    private BigDecimal faceScore;
    /**
     * 人脸供应商
     */
    @JSONField(name = "face_provider")
    private String faceProvider;
    /**
     * 人脸照片
     */
    @JSONField(name = "face_pic_base64")
    private String facePicBase64;
    /**
     * 人脸时间
     */
    @JSONField(name = "face_time")
    private Long faceTime;
    /**
     * 人脸照片后缀
     */
    @JSONField(name = "face_pic_extension")
    private String facePicExtension;

}
