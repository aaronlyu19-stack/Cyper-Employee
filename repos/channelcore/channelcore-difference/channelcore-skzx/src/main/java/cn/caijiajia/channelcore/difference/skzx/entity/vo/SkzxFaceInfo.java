package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * 360数科智信授信人脸识别信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxFaceInfo implements Serializable {

    private static final long serialVersionUID = 6013741887352585697L;
    /**
     * 活体信息采集时
     * yyyyMMddHHmmss
     */
    @NotBlank(message = "活体信息采集时不能为空")
    private String assayTime;
    /**
     * 活体来源
     * 采集 SDK
     * FACEAA: face++
     * SENSETIME: 商汤
     * ALIFACE : 阿里云
     */
    @NotBlank(message = "活体来源不能为空")
    private String assayType;
    /**
     * 最佳照片
     * 图片文件转 Base64 字符串
     */
    @NotBlank(message = "最佳照片不能为空")
    private String best;

}
