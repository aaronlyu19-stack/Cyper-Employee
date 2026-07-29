package cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 实名认证请求参数
 *
 * @author liuchenglong
 * @date 2025-08-13 16:16
 */
@Data
@Accessors(chain = true)
public class AuditRealNameAuthentiReq {

    /**
     * 姓名
     **/
    private String name;
    /**
     * 手机号
     **/
    private String mobile;
    /**
     * 身份证号
     **/
    private String idNo;
    /**
     * 身份证-正面
     **/
    private ImageInfoReq idFront;
    /**
     * 身份证-背面
     **/
    private ImageInfoReq idBack;
    /**
     * 活体-大头照
     **/
    private ImageInfoReq liveNess;
    /**
     * 流水号
     **/
    private String bizSerialNo;
    /**
     * 身份证手机号合并md5
     **/
    private String uid;
    /**
     * 渠道
     **/
    private String channel;

    @Data
    @Accessors(chain = true)
    public static class ImageInfoReq {
        /**
         * 文件路径 不包含文件名
         */
        @ApiModelProperty("影像路径")
        private String filePath;

        /**
         * 文件桶
         */
        @ApiModelProperty("影像存储桶(bucketName)")
        private String bucketName;

        /**
         * 文件名
         */
        @ApiModelProperty("文件名")
        private String fileName;

        /**
         * 文件标签
         */
        @ApiModelProperty("文件标签")
        private String tag;

        @ApiModelProperty("文件base64")
        private String imgBase64;


    }
}
