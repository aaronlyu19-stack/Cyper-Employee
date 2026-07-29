package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 联系人类型
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbRespCode {
    SUCCESS("请求成功"),
    SYSTEM_ERROR_RETRY_LATER("系统异常，请稍后重试"),
    NEED_VERIFY_INSTITUTION_SMS("需要验证码验证"),
    NEED_VERIFY_FACE("需要人脸验证"),
    NEED_UPLOAD_IDENTITY_PIC("需要补充身份证照片"),
    RECORD_NOT_EXISTS("记录不存在"),
    INVALID_PARAM("参数校验不通过"),
    BUSINESS_FAIL("业务异常"),
    ACCESS_FORBIDDEN("禁止访问"),
    ;

    private String desc;

}
