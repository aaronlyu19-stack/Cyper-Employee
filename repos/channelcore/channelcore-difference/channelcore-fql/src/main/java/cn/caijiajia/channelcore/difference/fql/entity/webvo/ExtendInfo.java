package cn.caijiajia.channelcore.difference.fql.entity.webvo;

import cn.caijiajia.channelcore.facade.Request;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @description: 授信/交易扩展资料
 * @author: xiajiyun
 * @createDate: 2023-03-29 10:25 上午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtendInfo implements Request, Serializable {

    private static final long serialVersionUID = -1714926753678883644L;
    /**
     * 联系人列表
     */
    @Valid
    @NotNull(message = "联系人列表不能为空")
    private List<Contact> contactList;

    /**
     * 刷脸信息
     */
    @Valid
    @NotNull(message = "刷脸信息不能为空")
    private Face face;

    /**
     * ocr信息
     */
    @Valid
    @NotNull(message = "ocr信息不能为空")
    private Ocr ocr;

    /**
     * 风控数据
     */
    private SecurityParam securityParam;

    /**
     * 补充信息
     */
    private Supplement supplement;

    /**
     * 户等级分类
     * S、A、B、C
     */
    private String userClass;

    /**
     * 联系人
     * 1、固定传两位联系人
     * <p>
     * 2、父母/配偶/兄弟姐妹  选其一填写，同事/朋友/同乡 选其一填写
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Contact implements Serializable {

        private static final long serialVersionUID = 6448022223411551287L;
        /**
         * 联系人关系
         * 父母/配偶/兄弟姐妹
         * <p>
         * 同事/朋友/同乡
         */
        @NotBlank(message = "联系人关系不能为空")
        private String relation;

        /**
         * 联系人
         */
        @NotBlank(message = "联系人不能为空")
        private String mobile;

        /**
         * 联系人姓名
         */
        @NotBlank(message = "联系人姓名不能为空")
        private String name;
    }

    /**
     * 刷脸信息
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Face implements Serializable {

        private static final long serialVersionUID = 6718269183936989326L;
        /**
         * 验证状态
         * 0-失败
         * <p>
         * 1-成功
         * <p>
         * 2-未查询到结果
         * <p>
         * 当不为2时，以下字段才有返回
         */
        @NotBlank(message = "验证状态不能为空")
        private String verifyResult;

        /**
         * 刷脸分数
         */
        private String confidence;

        /**
         * 第三方供应商
         * KS-默认旷世科技
         * <p>
         * YOT-优图
         * <p>
         * YT-依图
         */
        private String supplierCode;

        /**
         * 刷脸图片下载地址
         * 12h内有效 (URLEncode编码处理)
         */
        private String imageBest;

    }

    /**
     * ocr信息
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Ocr implements Serializable {

        private static final long serialVersionUID = -6119145599254852209L;
        /**
         * 身份证个人信息页地址
         * 12h内有效 (URLEncode编码处理)
         */
        @NotBlank(message = "身份证个人信息页地址不能为空")
        private String creditFrontUrl;

        /**
         * 身份证国徽页地址
         * 12h内有效 (URLEncode编码处理)
         */
        @NotBlank(message = "身份证国徽页地址不能为空")
        private String creditBackUrl;

        /**
         * 签发机关
         */
        @NotBlank(message = "签发机关不能为空")
        private String agency;

        /**
         * 有效期-起始日期
         */
        @NotBlank(message = "有效期-起始日期不能为空")
        private String validDateBegin;

        /**
         * 有效期-结束日期
         */
        @NotBlank(message = "有效期-结束日期不能为空")
        private String validDateEnd;

        /**
         * 民族
         */
        @NotBlank(message = "民族不能为空")
        private String nation;

        /**
         * 出生年月
         */
        @NotBlank(message = "出生年月不能为空")
        private String birthday;

        /**
         * 住址
         */
        @NotBlank(message = "住址不能为空")
        private String address;

        /**
         * 性别
         */
        @NotBlank(message = "性别不能为空")
        private String gender;

    }

    /**
     * 风控数据
     * 下单ip、设备、位置等信息
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SecurityParam implements Serializable {

        private static final long serialVersionUID = -5642660676731552075L;
        /**
         * 用户ip
         */
        private String ipAddress;

        /**
         * 用户下单环境
         */
        private String equipmentName;

        /**
         * HTTP来源地址
         */
        private String httpRefer;

        /**
         * 设备机器码
         */
        private String machineCode;

        /**
         * 位置信息
         */
        private PositionInfo positionInfo;

        /**
         * 设备类型
         */
        @NotBlank(message = "设备类型不能为空")
        private String equipmentType;

        /**
         * 总存储容量（GB）
         */
        private String totalStorage;

        /**
         * 手机型号
         */
        private String model;

        /**
         * 操作系统版本号
         */
        private String osVersion;

    }

    /**
     * 补充信息
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Supplement implements Serializable {

        private static final long serialVersionUID = -8297132633996162706L;
        /**
         * 单位名称
         */
        private String company;

        /**
         * 单位地址-省名称
         */
        private String workProvince;

        /**
         * 单位地址-省行政编码
         */
        private String workProvinceCode;

        /**
         * 单位地址-市名称
         */
        private String workCity;

        /**
         * 单位地址-市行政编码
         */
        private String workCityCode;

        /**
         * 单位地址-区名称
         */
        private String workCounty;

        /**
         * 单位地址-区行政编码
         */
        private String workCountyCode;

        /**
         * 单位地址-详细地址
         */
        private String companyAddress;

        /**
         * 所属行业编号
         */
        private String industryCategory;

        /**
         * 职业编号
         */
        private String occupation;

        /**
         * 职务名称编号
         */
        private String occupationCode;

        /**
         * 职称编号
         */
        private String professionalTitle;

        /**
         * 月收入编号
         */
        private String salaryId;

        /**
         * 负债情况编号
         */
        private String debtRank;

        /**
         * 婚姻情况编号
         */
        private String maritalStatus;

        /**
         * 电子邮箱
         */
        @NotBlank(message = "电子邮箱不能为空")
        private String email;

        /**
         * 居住地址-省名称
         */
        private String liveProvince;

        /**
         * 居住地址-省行政编码
         */
        private String liveProvinceCode;

        /**
         * 居住地址-市名称
         */
        private String liveCity;

        /**
         * 居住地址-市行政编码
         */
        private String liveCityCode;

        /**
         * 居住地址-区名称
         */
        private String liveCounty;

        /**
         * 居住地址-区行政编码
         */
        private String liveCountyCode;

        /**
         * 居住地址-详细地址
         */
        private String liveAddress;
    }

    /**
     * 位置信息
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PositionInfo  implements Serializable{

        private static final long serialVersionUID = 3243655229857664965L;
        /**
         * 经度
         */
        @NotBlank(message = "经度不能为空")
        private String longitude;
        /**
         * 纬度
         */
        @NotBlank(message = "纬度不能为空")
        private String latitude;

        /**
         * ios：wgs84(地心坐标系)
         * <p>
         * 安卓：bd09(百度坐标系)
         */
        private String coordType;

        /**
         * 省名称
         */
        private String province;

        /**
         * 省行政编码
         */
        private String provinceCode;

        /**
         * 市名称
         */
        private String city;

        /**
         * 市行政编码
         */
        private String cityCode;

        /**
         * 区名称
         */
        private String county;

        /**
         * 区行政编码
         */
        private String countyCode;

        private String street;
    }


}
