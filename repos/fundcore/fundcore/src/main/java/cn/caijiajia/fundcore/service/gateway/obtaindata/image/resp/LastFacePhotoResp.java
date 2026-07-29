package cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author liuchenglong
 * @date 2021/09/22 下午5:11
 */
@Accessors(chain = true)
@Data(staticConstructor = "build")
public class LastFacePhotoResp {


    /**
     * uid : 26c5ec55-2e75-4ad9-a735-246379e5766a
     * photo1 : 2cfb61dd-ec5f-46d7-93a4-08427aa94ff2
     * s3BucketName : huanbei-loan
     * supplier : ST
     * channel :
     * folderName : encryptFacePhotoSt
     * event : APP
     * uploadTime : 1632294157000
     */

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
    private Long uploadTime;
    private Date createdAt;

}
