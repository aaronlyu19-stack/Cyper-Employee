package cn.caijiajia.customercenter.base.resp.customer;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.Map;

/**
 * 客户影像信息
 *
 * @author 刘豪
 * @date 2025/9/4 15:36
 */
@Getter
@Setter
@Builder
public class CustomerImageDto {

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private String uid;

    /**
     * 影像ID
     */
    @ApiModelProperty("影像ID")
    private String imgId;

    /**
     * 采集场景
     */
    @ApiModelProperty("采集场景")
    private String sceneCode;

    /**
     * 采集场景中文名称
     */
    @ApiModelProperty("采集场景中文名称")
    private String sceneName;

    /**
     * 影像类型
     */
    @ApiModelProperty("影像类型")
    private String imgType;

    /**
     * 影像类型中文名称
     */
    @ApiModelProperty("影像类型中文名称")
    private String imgTypeName;


    /**
     * 供应商
     */
    @ApiModelProperty("供应商")
    private String supplier;

    /**
     * 渠道
     */
    @ApiModelProperty("渠道")
    private String channel;

    /**
     * 对客采集时间
     */
    @ApiModelProperty("对客采集时间")
    private Date collectAt;

    /**
     * 文件类型
     */
    @ApiModelProperty("文件类型")
    private String fileType;

    /**
     * 文件格式
     */
    @ApiModelProperty("文件格式")
    private String fileFormat;

    /**
     * 文件大小(单位: 比特 Bit）
     */
    @ApiModelProperty("文件大小(单位: 比特 Bit）")
    private Long fileSize;

    /**
     * 文件状态
     */
    @ApiModelProperty("文件状态")
    private String status;

    /**
     * 是否加密
     */
    @ApiModelProperty("是否加密")
    private String encryptFlag;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private Date updatedAt;

    /**
     * 图片base64
     */
    @ApiModelProperty("图片base64")
    private String imgBase64;

    /**
     * 文件目录
     */
    @ApiModelProperty("文件目录")
    private String filePath;

    /**
     * 文件名
     */
    @ApiModelProperty("文件名")
    private String fileId;

    /**
     * 桶名
     */
    @ApiModelProperty("桶名")
    private String bucketName;

    /**
     * 图片正面缺边分数，越大越缺边
     */
    @ApiModelProperty("图片正面缺边分数，越大越缺边")
    private String frontBrokenScore;

    /**
     * 图片正面ocr分数，越大越缺边
     */
    @ApiModelProperty("图片正面ocr分数，越大越缺边")
    private String frontOcrScore;

    /**
     * 图片反面缺边分数，越大越清晰
     */
    @ApiModelProperty("图片反面缺边分数，越大越清晰")
    private String backBrokenScore;

    /**
     * 图片反面ocr分数，越大越清晰
     */
    @ApiModelProperty("图片反面ocr分数，越大越清晰")
    private String backOcrScore;



}
