package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 18:14
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IdCardOcrInfo implements Serializable {
    private static final long serialVersionUID = -4081320255092860156L;
    /**
     * 身份证正面照片
     * 图片文件转 Base64 字符串
     */
    @NotBlank(message = "身份证正面照片必填")
    private String positive;

    /**
     * 身份证反面照片
     * 图片文件转 Base64 字符串
     */
    @NotBlank(message = "身份证反面照片必填")
    private String negative;

    /**
     * 姓名(OCR)
     * 此项 OCR 结果经用户确认
     */
    private String nameOCR;

    /**
     * 身份证号码(OCR)
     * 此项 OCR 结果经用户确认
     */
    private String idCardNoOCR;

    /**
     * 身份证有效期开始时间(OCR)
     * 格式： yyyyMMdd
     */
    private String beginTimeOCR;

    /**
     * 身份证有效期(OCR)
     * 有效期最后一天，如20200921或长期
     */
    private String duetimeOCR;

    /**
     * 身份证地址(OCR)
     */
    private String addressOCR;

    /**
     * 性别(OCR)
     * M:男 F:女
     */
    private String sexOCR;

    /**
     * 民族(OCR)
     */
    private String ethnicOCR;

    /**
     * 签发机关(OCR)
     */
    private String issueOrgOCR;
}
