package cn.caijiajia.channelcoreapi.constants.imagedata;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 影像件类型
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum ImageType {
    /**
     * 身份证正面(人像)
     */
    IDCARD_FRONT("idCardFront"),
    /**
     * 身份证反面(国徽)
     */
    IDCARD_BACK("idCardBack"),
    /**
     * 人脸照片
     */
    FACE_PHOTO("facePhoto"),
    /**
     * 协议照
     */
    CONTRACT("contract"),
    /**
     * 人脸第一张
     */
    FACE01("facePhoto01"),
    /**
     * 人脸第二张
     */
    FACE02("facePhoto02"),
    /**
     * 人脸第三张
     */
    FACE03("facePhoto03"),
    /**
     * 人脸第四张
     */
    FACE04("facePhoto04");

    private final String desc;
}
