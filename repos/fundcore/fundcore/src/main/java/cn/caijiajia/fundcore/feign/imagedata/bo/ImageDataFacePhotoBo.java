package cn.caijiajia.fundcore.feign.imagedata.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Access;
import java.util.Date;

/**
 * 人脸照片信息
 * @author 黄士民
 * @date 2025/11/3 17:34
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImageDataFacePhotoBo {

    private String uid;
    private String photo1;
    private String photo2;
    private String photo4;
    private String photo3;
    private String s3BucketName;
    private String supplier;
    private String channel;
    private String folderName;
    private String event;
    private Date uploadTime;
    private Date createdAt;
}


/**
 * 样例
 * uid : 26c5ec55-2e75-4ad9-a735-246379e5766a
 * photo1 : 2cfb61dd-ec5f-46d7-93a4-08427aa94ff2
 * s3BucketName : huanbei-loan
 * supplier : ST
 * channel :
 * folderName : encryptFacePhotoSt
 * event : APP
 * uploadTime : 1632294157000
 */