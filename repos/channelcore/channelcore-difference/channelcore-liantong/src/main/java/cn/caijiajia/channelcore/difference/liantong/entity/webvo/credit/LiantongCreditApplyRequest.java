package cn.caijiajia.channelcore.difference.liantong.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongCreditApplyRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 668644025749668458L;
    @NotBlank(message = "授信流水号不能为空")
    private String creditNo;

    private String hzfUserNo;

    @NotBlank(message = "身份证不能为空")
    private String certNo;

    private String bankCode;

    private String bankName;

    private String bankCard;

    private String bankMobile;

    @NotBlank(message = "人脸识别照片不能为空")
    private String faceReconImage;

    private String faceReconNo;

    @NotNull(message = "平台征信数据不能为空")
    @Valid
    private OtherCreditInfo otherCreditInfo;

    private String channel;

    //预授信类型：0 正常预授信 1 补充预授信
    private String type;


    /**
     * 平台征信数据
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OtherCreditInfo {

        @NotNull(message = "用户基础信息不能为空")
        @Valid
        private UserInfo userInfo;

        @NotNull(message = "联系人信息不能为空")
        @Valid
        private List<Person> person;

        @NotNull(message = "OCR信息不能为空")
        @Valid
        private Ocr ocr;

        @NotNull(message = "反欺诈信息不能为空")
        @Valid
        private DeviceInfo deviceInfo;

        @NotNull(message = "工作单位信息不能为空")
        @Valid
        private Company company;

    }

    /**
     * 用户基础信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {

        @NotBlank(message = "申请人姓名不能为空")
        private String custName;

        @NotBlank(message = "申请人身份证号不能为空")
        private String custCertNo;

        @NotBlank(message = "申请人手机号不能为空")
        private String custMobile;

        @NotBlank(message = "申请人年龄不能为空")
        private String custAge;

        @NotBlank(message = "申请人性别不能为空")//M 男 F 女
        private String custGender;

        @NotBlank(message = "学历不能为空")
        private String custEducation;

        @NotBlank(message = "联系地址不能为空")
        private String custAddress;

        @NotBlank(message = "中文联系地址不能为空")
        private String custAddressCN;

        @NotBlank(message = "详细地址不能为空")
        private String custAddressDetails;

        @NotBlank(message = "婚姻不能为空")//10	未婚20	已婚30	丧偶40	离婚
        private String custMarital;

        //个人年收入
        private String custYearIncome;

        //家庭年收入
        private String custFamilyYearIncome;

    }

    /**
     * 联系人信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Person {

        @JSONField(name = "person_mobile")
        @NotBlank(message = "联系人手机不能为空")
        private String personMobile;

        @JSONField(name = "person_name")
        @NotBlank(message = "联系人姓名不能为空")
        private String personName;

        @JSONField(name = "person_relation")
        @NotBlank(message = "联系人关系不能为空")
        private String personRelation;

    }

    /**
     * OCR
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Ocr {

        @NotBlank(message = "身份证_姓名不能为空")
        private String ocrName;

        @NotBlank(message = "身份证_地址不能为空")
        private String ocrAddress;

        @NotBlank(message = "身份证_身份证号不能为空")
        private String ocrCertNo;

        @NotBlank(message = "身份证_有效日期不能为空")
        private String ocrValidDate;

        @NotBlank(message = "证件正面照片不能为空")
        private String certFrontImage;

        @NotBlank(message = "证件反面照片不能为空")
        private String certBackImage;

        @NotBlank(message = "身份证_签发机关不能为空")
        private String ocrIssuedBy;

        @NotBlank(message = "身份证_民族不能为空")
        private String ocrNation;

        private String ocrBirthday;

    }

    /**
     * 反欺诈 - deviceInfo
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeviceInfo {

        private String longitude;

        private String latitude;

        @NotBlank(message = "手机型号不能为空")
        private String mobileType;

        @NotBlank(message = "手机制造商不能为空")
        private String manufacturers;

        @NotBlank(message = "Ios/安卓/其他不能为空")
        private String systemType;

        private String mac;

        private String deviceversion;

        private String uuid;

        private String idfv;

        private String idfa;

        private String androidId;

        private String meid;

        private String imei;

        @NotBlank(message = "ip不能为空")
        private String ip;

        private String networkType;

        private String locationSytesmType;

        private String appChannel;

    }

    /**
     * 公司信息-company
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Company {

        @NotBlank(message = "工作单位名称不能为空")
        private String companyName;

        @NotBlank(message = "工作单位所在地区不能为空")
        private String companyArea;

        @NotBlank(message = "工作单位所在地区 省-市-区不能为空")
        private String companyAreaCN;

        @NotBlank(message = "工作单位具体地址不能为空")
        private String companyAddress;

        private String department;

        private String job;

        private String companyMail;


        @NotBlank(message = "职业不能为空")
        private String custProfession;

        private String companyTel;

        private String jobAge;

    }

}
