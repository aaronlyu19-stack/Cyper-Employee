package cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * <strong>审核申请</strong>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BairongCreditApplyRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 668644073679668458L;
    /**
     * 平台授信流水号
     **/
    @NotNull(message = "‘平台授信流水号’不能为空")
    private Integer applyId;
    /**
     * 基本信息
     **/
    @NotNull(message = "‘基本信息’不能为空")
    @Valid
    private BasicInfo basicInfo;
    /**
     * 实名信息
     **/
    @NotNull(message = "‘实名信息’不能为空")
    @Valid
    private IdInfo idInfo;
    /**
     * 活体信息
     **/
    @NotNull(message = "‘活体信息’不能为空")
    @Valid
    private LivingInfo livingInfo;
    /*
     * 紧急联系人信息
     * */
//    @NotNull(message = "‘紧急联系人信息’不能为空")
//    @Valid
    private List<ContactInfo> contactInfo;
    /**
     * 补充信息
     **/
//    @NotNull(message = "‘补充信息’不能为空")
//    @Valid
    private SupplementInfo supplementInfo=new SupplementInfo();
    /**
     * 设备信息
     **/
//    @NotNull(message = "‘设备信息’不能为空")
//    @Valid
    private DeviceInfo deviceInfo;
    /**
     * 用户渠道id
     **/
    @NotNull(message = "‘用户渠道id’不能为空")
    private Integer agentId;
    /**
     * 用户渠道名称
     **/
    @NotBlank(message = "‘用户渠道名称’不能为空")
    private String agentName;
    /**
     * 扩展字段
     **/
    private Map<String, Object> extendInfo;


    /**
     * 基本信息basicInfo
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BasicInfo {
        /**
         * 注册手机号
         **/
        @NotBlank(message = "‘注册手机号’不为空")
        private String phone;
        /**
         * 住宅所在省
         **/
        private String houseProvince;
        /**
         * 住宅所在省代码
         **/
        private String houseProvinceId;
        /**
         * 住宅所在市
         **/
        private String houseCity;
        /**
         * 住宅所在市代码
         **/
        private String houseCityId;
        /**
         * 住宅所在区
         **/
        private String houseDistrict;
        /**
         * 住宅所在区县代码
         **/
        private String houseDistrictId;
        /**
         * 住宅详细地址
         **/
//        @NotBlank(message = "‘住宅详细地址’不为空")
        private String houseAddress;
        /**
         * 公司名称
         **/
//        @NotBlank(message = "‘公司名称’不为空")
        private String companyName;
        /**
         * 公司所在省
         **/
        private String companyProvince;
        /**
         * 公司所在省代码
         **/
        private String companyProvinceId;
        /**
         * 公司所在市
         **/
        private String companyCity;
        /**
         * 公司所在市代码
         **/
        private String companyCityId;
        /**
         * 公司所在区
         **/
        private String companyDistrict;
        /**
         * 公司所在区县代码
         **/
        private String companyDistrictId;
        /**
         * 公司详细地址
         **/
//        @NotBlank(message = "‘公司详细地址’不为空")
        private String companyAddress;
        /**
         * 学历
         **/
//        @NotBlank(message = "‘学历’不为空")
        private String degree;

        /**
         * 婚姻状况
         **/
//        @NotBlank(message = "‘婚姻状况’不为空")
        private String marriage;

    }

    /**
     * 实名信息idInfo
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IdInfo {
        /**
         * 姓名
         **/
        @NotBlank(message = "‘姓名’不为空")
        private String name;
        /**
         * 身份证号码
         **/
        @NotBlank(message = "‘身份证号码’不为空")
        private String cid;
        /**
         * 性别0-女；1-男
         **/
        @NotNull(message = "‘性别’不能为空")
        private Integer gender;
        /**
         * 身份证住址
         **/
        @NotBlank(message = "‘身份证住址’不能为空")
        private String address;
        /**
         * 身份证签发机关
         **/
        @NotBlank(message = "‘身份证签发机关’不能为空")
        private String issuedBy;
        /**
         * 身份证有效起始日期
         **/
        @NotBlank(message = "‘身份证有效起始日期’不能为空")
        private String validStartDate;
        /**
         * 身份证有效截止日期
         **/
        @NotBlank(message = "‘身份证有效截止日期’不能为空")
        private String validEndDate;
        /**
         * 民族
         **/
        @NotBlank(message = "‘民族’不能为空")
        private String nation;
    }

    /**
     * 活体信息livingInfo
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LivingInfo {
        /**
         * 活体供应商 0-旷视；1-商汤；2-腾讯云；3-阿里；4-敏识
         **/
        @NotNull(message = "‘活体供应商’不为空")
        private Integer checkType;

    }

    /**
     * 紧急联系人信息contactInfo
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContactInfo {
        /**
         * 联系人姓名
         **/
        @NotBlank(message = "‘联系人姓名’不能为空")
        private String name;
        /**
         * 联系人电话
         **/
        @NotBlank(message = "‘联系人电话’不能为空")
        private String phone;
        /**
         * 联系人关系
         **/
        @NotBlank(message = "‘联系人关系’不能为空")
        private String relation;

        /**
         * 联系人顺序
         * 联系人顺序
         **/
        @NotNull(message = "‘联系人顺序’不能为空")
        private Integer sort;
    }

    /**
     * 补充信息supplementInfo
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplementInfo {
        /**
         * 职业
         **/
//        @NotBlank(message = "‘职业’不能为空")
        private String occupation;
    }

    /**
     * 设备信息deviceInfo
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeviceInfo {
        /**
         * 安卓imei 仅Android， android 10以上为空
         **/
        private String imei;
        /**
         * 安卓id 仅Android
         **/
        private String androidId;
        /**
         * OAID 仅Android
         **/
        private String OAID;
        /**
         * idfv IOS传
         **/
        private String idfv;
        /**
         * idfa IOS传
         **/
        private String idfa;
        /**
         * 是否ios
         **/
        private Boolean isIos;
        /**
         * 操作系统版本号
         **/
        private String osVersion;
        /**
         * 手机型号
         **/
        private String model;
        /**
         * 总内存（GB）
         **/
        private String totalMemory;
        /**
         * 总存储空间（GB）
         **/
        private String totalStorage;
        /**
         * 是否越狱 IOS传
         **/
        private Boolean isJailBreak;
        /**
         * 网络环境
         **/
        private String networkType;
        /**
         * 网络运营商
         **/
        private String networkOperator;
        /**
         * 移动网络类型
         **/
        private String mobileNetworkType;
        /**
         * 当前在用网络的mac地址
         **/
        private String usingNetMac;
        /**
         * 附近网络
         **/
        private List wifi;
        /**
         * 国际移动用户识别码
         **/
        private String imsi;
        /**
         * 是否模拟器
         **/
        private String isSimulator;
        /**
         * 是否root 仅对安卓；0-未root；1-root
         **/
        private String hasRoot;
        /**
         * 获取手机SIM序列号
         **/
        private String sim;
        /**
         * 实时IP
         **/
//        @NotBlank(message = "‘实时IP’不能为空")
        private String ip;
        /**
         * 经纬度信息 x=经度，y=纬度
         **/
//        @NotNull(message = "‘经纬度信息’不能为空")
        private Map<String, String> gps;

    }

}
