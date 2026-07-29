package cn.caijiajia.channelcore.openapi.constant.hello;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * hello检测类型
 */
@Getter
@AllArgsConstructor
public enum HelloCheckType {
    NO_CHEK("00","无需检查"),
    FACE_CHEK("01","人脸识别"),
    SMS_CHEK("02","短信验证");

    private final String code;
    private final String desc;
}
