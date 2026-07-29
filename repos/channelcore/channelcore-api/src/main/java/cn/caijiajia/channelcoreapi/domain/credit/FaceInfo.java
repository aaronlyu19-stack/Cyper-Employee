package cn.caijiajia.channelcoreapi.domain.credit;

import cn.caijiajia.channelcoreapi.constants.imagedata.OcrSupplier;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <pre>
 * 人脸识别信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class FaceInfo implements Serializable {

    private static final long serialVersionUID = -7668883170771588222L;
    /**
     * 照片 大头照-下载地址
     * 对应url下载，该值是url地址
     * 对于sftp下载，该值是sftp传输参数json字符串
     */
    private String facePhoto;
    /**
     * 照片 大头照-base64
     */
    private String facePhotoBase64;
    /**
     * 人脸识别运营商
     */
    private OcrSupplier supplier;

}
