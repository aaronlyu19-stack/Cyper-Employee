package cn.caijiajia.fundcore.feign.imagedata.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 身份证图片信息
 * @author 黄士民
 * @date 2025/11/3 20:08
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IdCardImageInfoBo {

    private Long id;
    private String uid;
    private String idcardFront;
    private String idcardBack;
    private String idcardFrontCutting;
    private String idcardBackCutting;
    private String event;
    private String channel;
    private String s3BucketName;
    private String idcardFrontFolderName;
    private String idcardBackFolderName;
    private Date uploadTime;
    private Date createdAt;
    private Date updatedAt;
    private String source;
}
