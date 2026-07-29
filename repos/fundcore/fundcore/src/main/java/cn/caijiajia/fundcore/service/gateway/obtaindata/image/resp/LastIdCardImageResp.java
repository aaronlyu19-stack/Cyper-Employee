package cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zengxiaojie
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LastIdCardImageResp {

    private Long id;
    private String uid;

    /**
     * 身份证正面地址
     */
    private String idcardFront;

    /**
     * 身份证背面地址
     */
    private String idcardBack;
    private String idcardFrontCutting;
    private String idcardBackCutting;
    /**
     * 触发事件 eg:APPLY
     */
    private String event;
    /**
     * 渠道，eg:HNB
     */
    private String channel;

    /**
     * 桶
     */
    private String s3BucketName;

    /**
     * 身份证正面文件夹
     */
    private String idcardFrontFolderName;
    /**
     * 身份证背面文件夹
     */
    private String idcardBackFolderName;
    private Date uploadTime;
    private Date createdAt;
    private Date updatedAt;
    private String source;

}
