package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件类型枚举
 * @author xiayu
 */
@Getter
@AllArgsConstructor
public enum RecordFileTypeEnum {
    FACE_PHOTO("/photo/face", "人脸识别照片"),
    ID_CARD_PHOTO("/photo/idCard", "身份证照片"),
    CONTRACT("/contract", "协议");
    ;

    private String path;
    private String msg;
}
