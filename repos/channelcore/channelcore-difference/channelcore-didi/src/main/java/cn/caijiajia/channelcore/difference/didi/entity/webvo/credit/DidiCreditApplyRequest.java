package cn.caijiajia.channelcore.difference.didi.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * <strong>审核申请</strong>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiCreditApplyRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 668644073679668458L;

    @NotBlank(message = "‘授信风控申请ID’不能为空")
    private String applicationId;

    @NotBlank(message = "‘合作模式’不能为空")
    private String applySource;

    @NotNull(message = "‘授信申请人信息’不能为空")
    @Valid
    private UserInfo userInfo;

    private JSONObject creditBizInfo;

    private JSONObject didiRcFeature;

    private Map<String, Object> extendsInfo;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {

        @NotBlank(message = "‘用户姓名’不为空")
        private String name;

        @NotBlank(message = "‘身份证ID’不为空")
        private String cardNo;

        private String phone;

        private String telephone;

        private String bankCardNo;

        private String userRole;

        private String idCardValidDate;

        private String address;

        @NotNull(message = "‘ocr解析的结果 ’不能为空")
        @Valid
        private OcrInfo ocrInfo;

        @NotBlank(message = "‘sftp路径’不为空")
        private String sftpDir;

        @NotNull(message = "‘身份证正面图片 ’不能为空")
        @Valid
        private Image idCardFrontInfo;

        @NotNull(message = "‘身份证反面面图片 ’不能为空")
        @Valid
        private Image idCardBackInfo;

        @NotNull(message = "‘人脸识别图片 ’不能为空")
        @Valid
        private Image livingImageInfo;

    }

    /**
     * ocr解析的结果
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OcrInfo {
        @NotBlank(message = "‘姓名’不为空")
        private String name;

        @NotBlank(message = "‘性别’不为空")
        private String gender;

        @NotBlank(message = "‘民族’不能为空")
        private String race;

        @NotBlank(message = "‘出生日期’不能为空")
        private String birthday;

        @NotBlank(message = "‘身份证标注住址’不能为空")
        private String address;

        @NotBlank(message = "‘身份证号码’不为空")
        private String idNo;

        @NotBlank(message = "‘身份证有效期’不能为空")
        private String validDate;

        @NotBlank(message = "‘签发机关’不能为空")
        private String authority;

    }

    /**
     * 图片信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Image {
        private String imageStatus;

        private String imageType;

        @NotBlank(message = "‘图片地址’不能为空")
        private String imageUrl;

    }

}
