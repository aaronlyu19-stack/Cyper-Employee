package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 影像文件类型
 * @Author: Xia Yu
 * @Description: 影像文件类型
 * @Date:Create: in 2024/7/2 14:20
 */
@Getter
@AllArgsConstructor
public enum HtjrFileTypeEnum {

    CARD_FRONT_PHOTO("身份证正面照片（人像面),照片采用base64编码"),
    CARD_BACK_PHOTO("身份证反面照片（国徽面）,照片采用base64编码"),
    FRONT_PHOTO("活体检测照片,照片采用base64编码"),
    HOLD_PHOTO("手持身份证照片,照片采用base64编码"),
    /**
     * 和
     * FRONT_PHOTO 的区别是，
     * FRONT_PHOTO 是只有人脸
     * 照， LIVEPHOTO1，
     * LIVEPHOTO2 除了人脸还包
     * 含周边的环境。
     */
    LIVEPHOTO1("活体环境照片 1,照片采用base64编码"),
    LIVEPHOTO2("活体环境照片 2,照片采用base64编码");

    private String desc;
}


