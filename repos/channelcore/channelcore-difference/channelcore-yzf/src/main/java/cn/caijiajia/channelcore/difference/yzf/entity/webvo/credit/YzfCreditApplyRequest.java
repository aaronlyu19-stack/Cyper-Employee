package cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <strong>审核申请</strong>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YzfCreditApplyRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 668644073679668458L;
    /**
     * 用户ID
     **/
    @NotBlank(message = "‘用户ID’不能为空")
    private String userId;
    /**
     * 申请单号
     **/
    @NotBlank(message = "‘申请单号’不能为空")
    private String applyNo;
    /**
     * 产品ID
     **/
    private String productId;
    /**
     * 用户信息
     **/
    @NotNull(message = "‘用户信息’不能为空")
    @Valid
    private UserBaseInfo userBaseInfo;
    /**
     * 身份证OCR
     **/
    @NotNull(message = "‘身份证信息’不能为空")
    @Valid
    private IdentificationInfo identificationInfo;
    /**
     * 人脸识别
     **/
    @NotNull(message = "‘人脸信息’不能为空")
    @Valid
    private FaceInfo faceInfo;

    @NotNull(message = "‘联系人信息’不能为空")
    @Valid
    private ContactInfo contactInfo;
    /**
     * 银行卡信息
     **/
    private CreditCardInfo credictCardInfo;
    /**
     * 地理位置信息
     **/
    @NotNull(message = "‘地理位置信息’不能为空")
    @Valid
    private LocationInfo locationInfo;
    /**
     * 设备信息
     **/
    private DeviceInfo deviceInfo;


    /**
     * 用户信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserBaseInfo {
        /**
         * 手机号
         **/
        @NotBlank(message = "‘手机号’不为空")
        private String mobile;
        /**
         * 受教育程度
         **/
        @NotBlank(message = "‘学历’不为空")
        private String educationEnum;
        /**
         * 婚姻状况
         **/
        @NotBlank(message = "‘婚姻’不为空")
        private String marriageEnum;
        /**
         * 公司名称
         **/
        /*@NotBlank(message = "‘公司名称’不为空")*/
        private String companyName;
        /**
         * 职业
         **/
        @NotBlank(message = "‘职业’不为空")
        private String occupation;
        /**
         * 邮箱
         **/
        private String email;

    }

    /**
     * 身份证OCR
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IdentificationInfo {
        /**
         * 姓名
         **/
        @NotBlank(message = "‘身份证姓名’不为空")
        private String name;
        /**
         * 身份证正面
         **/
        @NotBlank(message = "‘身份证号’不为空")
        private String identificationNo;
        /**
         * 身份证反面
         **/
        @NotBlank(message = "‘身份证地址’不能为空")
        private String identificationAddress;
        /**
         * 身份证-有效期限
         **/
        @NotBlank(message = "‘身份证有效期限’不能为空")
        private String validDate;
        //有效期最后一天，如 20200921或长期
        /**
         * 身份证-民族
         **/
        @NotBlank(message = "‘身份证民族’不能为空")
        private String nation;
        /**
         * 身份证-签发机关
         **/
        @NotBlank(message = "‘身份证签发机关’不能为空")
        private String issueGroup;
        /**
         * 身份证正面
         **/
        @NotBlank(message = "‘身份证正面照片’不能为空")
        private String idcardFront;
        /**
         * 身份证反面
         **/
        @NotBlank(message = "‘身份证反面照片’不能为空")
        private String idcardBack;

    }

    /**
     * 人脸识别
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FaceInfo {
        ///格式： yyyyMMddHHmmss
        /**
         * 活体信息采集时间
         **/
        private String identifyScore;
        /**
         * 活体来源
         **/
        private String identifyResult;
        /**
         * 最佳照片
         **/
        private String hackScore;
        /**
         * 动作 1
         **/
        private String supplier;
        /**
         * 人脸识别-照片
         **/
        @NotBlank(message = "‘人脸识别-照片’不为空")
        private String facePhoto;

    }

    /**
     * 联系人
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContactInfo {
        ///10-父母 20-配偶 30-子女 40-亲戚 50-同学 60-同事 70-朋友
        /**
         * 联系人1姓名
         **/
        @NotBlank(message = "‘联系人1姓名’不能为空")
        private String closeName;
        /**
         * 联系人2手机号
         **/
        @NotBlank(message = "‘联系人1手机号’不能为空")
        private String closeMobile;
        /**
         * 联系人1关系
         **/
        private String closeRelationship;
        /**
         * 联系人2姓名
         **/
        @NotBlank(message = "‘联系人2姓名’不能为空")
        private String commonName;
        /**
         * 联系人2手机号
         **/
        @NotBlank(message = "‘联系人2手机号’不能为空")
        private String commonMobile;
        /**
         * 联系人2关系
         **/
        private String commonRelationship;
        private Integer contactCnt;
    }

    /**
     * 银行卡信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreditCardInfo {
        /**
         * 身份证号
         **/
        private String cardNo;
        /**
         * 手机号
         **/
        private String userMobile;
        /**
         * 姓名
         **/
        private String userName;
        /**
         * 银行卡号
         **/
        private String idNumber;
    }

    /**
     * 设备信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeviceInfo {
        /**
         * 品牌
         **/
        private String brand;
        /**
         * 设备类型
         **/
        private String osType;
        /**
         * 型号
         **/
        private String model;
        ///ios 拿不到 imei ，用的deviceUUID, 取不到时使用自己生成的 id安卓 Q 拿不到
        /**
         * serialNo手机序列号 全球唯一
         **/

        private String imei;
        /**
         * IMSI(国际移动用户识别码)
         **/
        private String imsi;

        private String deviceId;

        private String androidId;

        private String iccid;

        private String clientMac;

        private String idfaUuid;

        private String wifiName;

        private String wifiMac;

        private String memory;

        private String totalSpace;

        private String usefulSpace;

        private String screenResolution;

        private String networkStatus;

        private String dpi;

        private String height;

        private String width;

        private String power;

    }

    /**
     * 地理位置信息
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationInfo {
        //定位-经度
        private String meridian;
        //定位-纬度
        private String parallel;
        //定位-详细地址
        private String detailAddress;
        @NotBlank(message = "居住省不能为空")
        private String liveProvince;
        @NotBlank(message = "居住市不能为空")
        private String liveCity;
        @NotBlank(message = "居住区县不能为空")
        private String liveArea;
        @NotBlank(message = "居住-详细地址不能为空")
        private String liveDetailAddress;
        private String ip;
    }


}
