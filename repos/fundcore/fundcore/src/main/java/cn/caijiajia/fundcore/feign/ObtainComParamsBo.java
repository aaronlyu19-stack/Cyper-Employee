package cn.caijiajia.fundcore.feign;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 业务公用参数
 *
 * @author 黄士民
 * @date 2025/11/11 19:57
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ObtainComParamsBo {

    // ==================== 客户基本信息 ====================
    /**
     * 客户姓名
     */
    private String custName;
    /**
     * 姓名
     */
    private String name;
    /**
     * 用户手机号
     */
    private String userMobile;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 性别
     */
    private String sex;
    /**
     * 民族
     */
    private String nation;
    /**
     * 生日字符串
     */
    private String birthdayStr;
    /**
     * 生日
     */
    private Date birthday;
    /**
     * 学历
     */
    private String academic;
    /**
     * 婚姻状况
     */
    private String marriage;
    /**
     * 收入
     */
    private Integer income;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 彩家嘉ID
     */
    private String cjjId;

    // ==================== 身份证信息 ====================
    /**
     * 身份证号
     */
    private String idCardNo;
    /**
     * 身份证号
     */
    private String idNo;
    /**
     * 身份证签发机关
     */
    private String idCardOrgan;
    /**
     * 签发机关
     */
    private String issueGroup;
    /**
     * 身份证签发机关
     */
    private String idNoSignOffice;
    /**
     * 证件有效期
     */
    private String cardValidDate;
    /**
     * 证件有效期开始日期
     */
    private String cardValidDateBegin;
    /**
     * 证件有效期结束日期
     */
    private String cardValidDateEnd;
    /**
     * 身份证地址
     */
    private String idAddress;

    // ==================== 地址信息 ====================
    /**
     * 地址
     */
    private String address;
    /**
     * 居住地
     */
    private String residence;
    /**
     * 省份
     */
    private String province;
    /**
     * 城市
     */
    private String city;
    /**
     * 区域
     */
    private String area;

    /**
     * 客户中心接口解析前的地址
     */
    private String parseAddress;
    /**
     * 客户中心接口解析后的省份
     */
    private String parseProvince;
    /**
     * 客户中心接口解析后的城市
     */
    private String parseCity;
    /**
     * 客户中心接口解析后的区域
     */
    private String parseArea;
    /**
     * 省份编码
     */
    private String provinceCode;
    /**
     * 城市编码
     */
    private String cityCode;
    /**
     * 区域编码
     */
    private String areaCode;
    /**
     * 身份证省份
     */
    private String idProvince;
    /**
     * 身份证城市
     */
    private String idCity;
    /**
     * 身份证区域
     */
    private String idArea;
    /**
     * 身份证省份编码
     */
    private String idProvinceCode;
    /**
     * 身份证城市编码
     */
    private String idCityCode;
    /**
     * 身份证区域编码
     */
    private String idAreaCode;

    // ==================== 位置信息 ====================
    /**
     * IP地址
     */
    private String ip;
    /**
     * 客户端IP
     */
    private String clientIp;
    /**
     * 经度
     */
    private String meridian;
    /**
     * 纬度
     */
    private String parallel;

    // ==================== 联系人信息 ====================
    /**
     * 紧急联系人姓名
     */
    private String closeName;
    /**
     * 紧急联系人手机号
     */
    private String closeMobile;
    /**
     * 常用联系人姓名
     */
    private String commonName;
    /**
     * 常用联系人手机号
     */
    private String commonMobile;

    // ==================== 公司信息 ====================
    /**
     * 公司名称
     */
    private String companyName;

    // ==================== 银行卡信息 ====================
    /**
     * 借记卡号
     */
    private String debitCardNo;
    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 持卡人姓名
     */
    private String cardUserName;
    /**
     * 卡类型
     */
    private String cardType;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 银行预留手机号
     */
    private String bankPhone;
    /**
     * 超网银行卡号
     */
    private String supernetBankNo;

    // ==================== 设备信息 ====================
    /**
     * 操作系统
     */
    private String os;
    /**
     * 操作系统版本
     */
    private String osVersion;
    /**
     * 设备型号
     */
    private String model;
    /**
     * 设备品牌
     */
    private String brand;
    /**
     * 设备ID
     */
    private String deviceId;
    /**
     * IMEI(设备唯一标识)
     */
    private String imei;
    /**
     * ICCID(SIM卡唯一标识)
     */
    private String iccid;
    /**
     * IMSI(SIM卡标识)
     */
    private String imsi;
    /**
     * IDFA/UUID
     */
    private String idfaUuid;
    /**
     * MAC地址
     */
    private String mac;
    /**
     * 是否Root
     */
    private String isRoot;
    /**
     * Root状态
     */
    private String root;
    /**
     * BSSI
     */
    private String bssi;

    // ==================== 网络信息 ====================
    /**
     * 网络类型
     */
    private String networkType;
    /**
     * SSID(WiFi名称)
     */
    private String ssid;

    // ==================== 照片信息 ====================
    /**
     * 身份证正面照
     */
    private String idCardFont;
    /**
     * 身份证反面照
     */
    private String idCardBack;
    /**
     * 活体照片列表
     */
    private List<String> livePhotos;
    /**
     * 活体照片2
     */
    private List<String> livePhotos2;
    /**
     * 活体照片3
     */
    private List<String> livePhotos3;
    /**
     * 活体照片4
     */
    private List<String> livePhotos4;
    /**
     * 存储桶名称
     */
    private String bucketName;

    // ==================== 业务信息 ====================
    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 还呗侧LV0授信额度
     */
    private Integer creditLimit;
    /**
     * 还呗侧LV0授信额度
     */
    private Integer hbCreditLimit;
}
