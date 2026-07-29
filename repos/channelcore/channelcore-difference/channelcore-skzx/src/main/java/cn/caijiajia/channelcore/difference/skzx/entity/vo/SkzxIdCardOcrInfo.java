package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * 360数科智信授信身份证信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxIdCardOcrInfo implements Serializable {

    private static final long serialVersionUID = 9123205125873145996L;
    /**
     * 身份证正面照片
     * 图片文件转 Base64 字符串
     */
    @NotBlank(message = "身份证正面照片不能为空")
    private String positive;
    /**
     * 身份证反面照片
     * 图片文件转 Base64 字符串
     */
    @NotBlank(message = "身份证反面照片不能为空")
    private String negative;
    /**
     * 姓名(OCR)
     */
    private String nameOCR;
    /**
     * 身份证号码(OCR)
     */
    private String idCardNoOCR;
    /**
     * 身份证有效期开 始时间 (OCR)
     * yyyyMMdd
     */
    private String beginTimeOCR;
    /**
     * 身 份 证 有 效 期 (OCR)
     * 有效期最后一天，如 20200921 或长期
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
