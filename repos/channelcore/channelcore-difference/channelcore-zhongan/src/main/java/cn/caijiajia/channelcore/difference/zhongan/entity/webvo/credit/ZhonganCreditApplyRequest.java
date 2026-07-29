package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

/**
 * <strong>审核申请</strong>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganCreditApplyRequest extends ZhonganRequestBody {
    private static final long serialVersionUID = 368644073679668458L;

    @NotBlank(message = "‘唯一授信申请号 不为空")
    private String outerCreditApplyNo;

    @NotBlank(message = "授信时间 yyyy-MM-dd HH:mm:ss 不为空")
    private String creditApplyTime;

    @NotBlank(message = "‘申请人名称 不为空")
    private String name;

    @NotBlank(message = "‘证件类型 不为空")
    private String certiType;

    @NotBlank(message = "‘证件号码 不为空")
    private String certiNo;

    @NotBlank(message = "‘申请人手机号 不为空")
    private String mobile;

    @NotBlank(message = "‘证件正面照片（OSS地址）不为空")
    private String certFrontImageId;

    @NotBlank(message = "‘证件反面照片（OSS地址）不为空")
    private String certBackImageId;

    @NotBlank(message = "‘人脸识别照片（OSS地址）不为空")
    private String faceReconImageId;

    /** 授信申请金额 */
    private BigDecimal applyAmount;

    /** 放款银行卡信息 */
    private DebitCardInfo debitCardInfo;

    /** OCR信息 */
    @NotNull(message = "OCR信息 不为空 ")
    @Valid
    private OcrInfo ocrInfoDto;

    /** 平台征信数据 */
    @NotNull(message = "平台征信数据 不为空 ")
    @Valid
    private OtherCreditInfo otherCreditInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DebitCardInfo {

        @NotBlank(message = "‘银行卡号’不为空")
        private String cardNo;

        @NotBlank(message = "‘银行预留手机号’不为空")
        private String phoneNo;

        @NotBlank(message = "‘银行户名’不为空")
        private String cardName;

        @NotBlank(message = "‘发卡行’不为空")
        private String bankName;

        @NotBlank(message = "‘发卡行银行码’不为空")
        private String bankCode;

    }

    /**
     * ocr解析的结果
     **/
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OcrInfo {
        @NotBlank(message = "‘住址’不为空")
        private String address;

        @NotBlank(message = "‘生日’不为空 YYYY-MM-DD")
        private String birthday;

        @NotBlank(message = "‘性别’不能为空 男/女")
        private String gender;

        @NotBlank(message = "‘身份证号’不能为空")
        private String certiNo;

        @NotBlank(message = "‘姓名’不能为空")
        private String name;

        @NotBlank(message = "‘民族（汉字）’不为空")
        private String nation;

        @NotBlank(message = "‘签发机关’不能为空")
        private String issuedBy;

        @NotBlank(message = "‘有效开始日期’不能为空 YYYY-MM-DD")
        private String validPeriodBegin;

        @NotBlank(message = "‘有效结束日期’不能为空 YYYY-MM-DD")
        private String validPeriodEnd;

    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OtherCreditInfo {

        @NotBlank(message = "联系人1-手机 不能为空")
        private String contact1Mobile;


        @NotBlank(message = "联系人1-姓名 不能为空")
        private String contact1Name;


        @NotBlank(message = "联系人1-关系 不能为空")
        private String contact1Relation;


        @NotBlank(message = "联系人2-手机 不能为空")
        private String contact2Mobile;


        @NotBlank(message = "联系人2-姓名 不能为空")
        private String contact2Name;


        @NotBlank(message = "联系人2-关系 不能为空")
        private String contact2Relation;


        /** 学历 */
        private Integer filledDegree;


        /** 工作单位 */
        private String companyName;


        /** 工作地址 */
        private String companyAddress;


        /** 公司所在省 */
        private String companyAddrProvince;


        /** 公司所在市 */
        private String companyAddrCity;


        /** 公司所在区 */
        private String companyAddrArea;


        /** 月收入 */
        private String monthIncome;


        /** 所属行业
         * 1	机关事业单位
         * 2	金融/医疗/教育/科研
         * 3	私营业主/个体户
         * 4	建筑/制造/运输邮储
         * 5	批发零售/服务
         * 6	自由职业
         * 7	其他
         *
         * */
        private String industry;


        @NotNull(message = "婚姻状况 不能为空")
        private Integer marriage;


        @NotBlank(message = "联系地址_省 不能为空")
        private String contactProvince;


        @NotBlank(message = "联系地址_市 不能为空")
        private String contactCity;


        @NotBlank(message = "联系地址_区 不能为空")
        private String contactArea;


        @NotBlank(message = "联系地址 不能为空")
        private String contactAddress;


        @NotBlank(message = "详细地址 不能为空")
        private String detailedAddress;


        /** 月收入 */
        private Integer monthlyPay;


        /** 借款偏好 */
        private String loanPreference;


        /** 居住情况 */
        private Integer liveState;


        /** 活体检测分 */
        private String verifySimilarity;


        /** GPS纬度 */
        @JSONField(name = "gps_latitude")
        private String gpsLatitude;


        /** GPS经度 */
        @JSONField(name = "gps_longitude")
        private String gpsLongitude;


        /** 系统类型
         * IOS
         * Android
         * H5
         * Web
         * UK
         * */
        @JSONField(name = "mp_sys_type")
        private String mpSysType;

        /** 手机品牌、制造商
         * HUAWEI
         * Xiaomi
         * vivo
         * Apple
         * */
        @JSONField(name = "mp_manufacturer")
        private String mpManufacturer;

        private String idfa;


        private String imei;

        private String udid;


        private String uuid;

        private String idfv;


        /** 外网ip */
        @JSONField(name = "external_network_ip")
        private String externalNetworkIp;


        /** 系统版本 */
        @JSONField(name = "sys_version")
        private String sysVersion;

        /** 设备号 */
        @JSONField(name = "device_no")
        private String deviceNo;


        /** 设备名称 */
        @JSONField(name = "device_name")
        private String deviceName;


        /** 设备型号 */
        @JSONField(name = "device_model")
        private String deviceModel;


        /** 移动网络类型
         * 3G
         * 4G
         * */
        @JSONField(name = "network_mode")
        private String networkMode;


        /** 网络环境
         * WiFi-无线网络环境
         * Mobile-移动网络环境
         * */
        @JSONField(name = "network_environment")
        private String networkEnvironment;

        /** 网络运营商
         *CMCC-中国移动
         * CU-中国联通
         * CT-中国电信
         * */
        @JSONField(name = "network_carrier")
        private String networkCarrier;


        /** 是否越狱
         *仅对IOS
         * 0-未越狱
         * 1-越狱
         * */
        @JSONField(name = "prison_break")
        private String prisonBreak;


        /** 附近网络
         * WIFI名字
         * IOS仅所连网络
         * 安卓为wifi列表
         * */
        @JSONField(name = "network_wifi_list")
        private String networkWifiList;


        /** 是否root
         *仅对安卓
         * 0-未root
         * 1-root
         * */
        @JSONField(name = "is_root")
        private String isRoot;


        /** 获取手机SIM序列号 */
        private String sim;

        /** 是否模拟器
         *0-真机
         * 1-模拟器
         * */
        private String simulator;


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
