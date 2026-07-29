package cn.caijiajia.channelcore.difference.aqy.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 身份证信息
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyIdentificationInfo extends RestFulRequestBody {

    private static final long serialVersionUID = -7087797514679932789L;

    /**
     * 身份证-身份证号
     */
    @NotBlank(message = "身份证-身份证号不能为空")
    private String identificationNo;
    /**
     * 身份证-姓名
     */
    @NotBlank(message = "身份证-姓名不能为空")
    private String name;
    /**
     * 身份证-户籍地址
     */
    @NotBlank(message = "身份证-户籍地址不能为空")
    private String identificationAddress;
    /**
     * 身份证-有效期限
     */
    @NotBlank(message = "身份证-有效期限不能为空")
    private String validDate;
    /**
     * 身份证-民族
     */
    @NotBlank(message = "身份证-民族不能为空")
    private String nation;
    /**
     * 身份证-签发机关
     */
    @NotBlank(message = "身份证-签发机关不能为空")
    private String issueGroup;
    /**
     * 身份证-正面照片
     */
    @NotBlank(message = "身份证-正面照片不能为空")
    private String idcardFront;
    /**
     * 身份证-反面照片
     */
    @NotBlank(message = "身份证-反面照片不能为空")
    private String idcardBack;
}
