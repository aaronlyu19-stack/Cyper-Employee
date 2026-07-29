package cn.caijiajia.fundcore.feign.imagedata.bo;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 影像信息
 *
 * @author 黄士民
 * @date 2025/11/11 16:36
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueryImageInfoBo {

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 影像ID
     */
    private String imgId;

    /**
     * 采集场景
     */
    private String sceneCode;

    /**
     * 采集场景中文名称
     */
    private String sceneName;

    /**
     * 影像类型
     */
    private String imgType;
    /**
     * 影像类型中文名称
     */
    private String imgTypeName;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 业务序列号
     */
    private String bizSerial;

    /**
     * 存储介质
     */
    private String storageMedia;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 对客采集时间
     */
    private Date collectAt;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件格式
     */
    private String fileFormat;

    /**
     * 文件大小(单位: 比特 Bit）
     */
    private Long fileSize;

    /**
     * 文件状态
     */
    private String status;

    /**
     * 是否加密
     */
    private String encryptFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 图片base64
     */
    private String imgBase64;

    /**
     * 文件目录
     */
    private String filePath;
    /**
     * 文件名
     */
    private String fileId;

    /**
     * 桶名
     */
    private String bucketName;

    /**
     * 图片元数据
     */
    private JSONObject metaData;

    /**
     * 图片正面缺边分数，越大越缺边
     */
    private String frontBrokenScore;

    /**
     * 图片正面ocr分数，越大越缺边
     */
    private String frontOcrScore;

    /**
     * 图片反面缺边分数，越大越清晰
     */
    private String backBrokenScore;

    /**
     * 图片反面ocr分数，越大越清晰
     */
    private String backOcrScore;
}
