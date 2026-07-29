package cn.caijiajia.channelcoreapi.domain.credit;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;


/**
 * <pre>
 * 身份证信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class IdentificationInfo implements Serializable {

    private static final long serialVersionUID = 2942260059729332848L;
    /**
     * 身份证-身份证号
     */
    @Size(min = 18, max = 18, message = "身份证号长度不正确")
    @Pattern(regexp = "^[1-9]\\d{5}(19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$", message = "身份证号格式不正确")
    private String identificationNo;
    /**
     * 身份证-姓名
     */
    @Size(min = 2, max = 60, message = "客户姓名长度不正确")
    private String name;
    /**
     * 身份证-户籍地址
     */
    private String identificationAddress;
    /**
     * 身份证-有效期限
     * 格式 2018.10.10-2038.10.10  或者 2018.10.10-长期
     */
    private String validDate;
    /**
     * 民族
     */
    private String nation;
    /**
     * 签发机关
     */
    @Size(max = 50, message = "签发机关不能大于50位")
    private String issueGroup;
    /**
     * 身份证-正面照片-下载地址
     * 对应url下载，该值是url地址
     * 对于sftp下载，该值是sftp传输参数json字符串
     */
    private String idCardFront;
    /**
     * 身份证-正面照片-base64
     */
    private String idCardFrontBase64;
    /**
     * 身份证-反面照片-下载地址
     * 对应url下载，该值是url地址
     * 对于sftp下载，该值是sftp传输参数json字符串
     */
    private String idCardBack;
    /**
     * 身份证-反面照片-base64
     */
    private String idCardBackBase64;


}

