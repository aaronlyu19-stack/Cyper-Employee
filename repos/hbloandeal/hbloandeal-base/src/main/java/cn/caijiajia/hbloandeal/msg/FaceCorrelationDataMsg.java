package cn.caijiajia.hbloandeal.msg;

import cn.caijiajia.tradecommon.tradecollection.bo.BaseCollectionMsg;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.util.Date;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.common.msg
 * @date:2020/10/15
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FaceCorrelationDataMsg extends BaseCollectionMsg {

    /**
     * 人脸第1步影像图像-桶名
     */
    private String  livenessFirstImageBucketName;

    /**
     * 人脸第1步影像图像-桶文件路径
     */
    private String livenessFirstImageFilePath;

    /**
     * 人脸第1步影像图像-桶文件名称
     */
    private String livenessFirstImageFileName;

    /**
     * 人脸第2步影像图像-桶名
     */
    private String livenessSecondImageBucketName;

    /**
     * 人脸第2步影像图像-桶文件路径
     */
    private String livenessSecondImageFilePath;

    /**
     * 人脸第2步影像图像-桶文件名称
     */
    private String livenessSecondImageFileName;

    /**
     * 人脸第3步影像图像-桶名
     */
    private String livenessThirdImageBucketName;

    /**
     * 人脸第3步影像图像-桶文件路径
     */
    private String livenessThirdImageFilePath;

    /**
     * 人脸第3步影像图像-桶文件名称
     */
    private String livenessThirdImageFileName;

    /**
     * 人脸第4步影像图像-桶名
     */
    private String livenessFourthImageBucketName;

    /**
     * 人脸第4步影像图像-桶文件路径
     */
    private String livenessFourthImageFilePath;

    /**
     * 人脸第4步影像图像-桶文件名称
     */
    private String livenessFourthImageFileName;

    /**
     * 备注，获取失败时才传入
     */
    private String livenessRemark;

    /**
     * 采集时间
     */
    private Date createdAt;

    /**
     * 信息采集traceid
     */
    @JSONField(name="traceid")
    private String traceId;

}
