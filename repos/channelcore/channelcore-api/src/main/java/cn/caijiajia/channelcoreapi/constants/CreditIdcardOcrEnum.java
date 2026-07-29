package cn.caijiajia.channelcoreapi.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 异常码
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/17
 */
@Getter
@AllArgsConstructor
public enum CreditIdcardOcrEnum {

    /**
     * 通用
     */

    SYS_ERROR("500", "系统异常"),

    /**
     * 1001 识别成功 1002 识别失败 1003 验证成功 1004 验证失败
     */
    CREDIT_OCR_SUCCESS("1001", "识别成功"),
    CREDIT_OCR_FAIL("1002", "识别失败"),
    CREDIT_OCR_VERIFY_SUCCESS("1003", "验证成功"),
    CREDIT_OCR_VERIFY_FAIL("1004", "验证失败"),
    ;
    private final String code;

    private final String msg;



}
