package cn.caijiajia.customercenter.migration.customer.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 资产数据bo
 *
 * @author 黄士民
 * @date 2024/7/18 16:24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupplementInfoBo {

    private List<ImageInfo> imageInfoList;

    /**
     * 车辆正面
     */
    private String carLicenseFrontPhoto;

    /**
     * 车辆反面
     */
    private String carLicenseBackPhoto;

    /**
     * 车辆牌照
     */
    private String car;
    /**
     * 房产证照片
     */
    private String houseCertificatePhoto;
    /**
     * 住房类型
     * 自有住房，无房贷
     */
    private String house;

    /**
     * 学历
     */
    private String education;

    /**
     *专业
     */
    private String major;

    /**
     * 学校名称
     */
    private String school;

    /**
     * 学历类型 普通全日制
     */
    private String schoolSystem;

    /**
     * 身份证号
     */
    private String idNo;

    private CarLicenseFrontImageInfo carLicenseFrontImageInfo;

    private CarLicenseBackImageInfo carLicenseBackImageInfo;

    private VehicleLicenseDataCollect vehicleLicenseDataCollect;

    private HouseCertificateImageInfo houseCertificateImageInfo;

    private ExtendInfoBo extendInfo;

    @Data
    public static class ExtendInfoBo {
        /**
         * 车辆
         */
        private String car;

        /**
         * 房产
         */
        private String house;
    }

    @Data
    public static class HouseCertificateImageInfo {
        /**
         * 宽度
         */
        private String pixelHeight;

        /**
         * 长度
         */
        private String pixelWidth;

        /**
         * 创建时间
         * yyyy-MM-dd hh:mm:ss
         */
        private String creationDate;
    }


    @Data
    public static class VehicleLicenseDataCollect {
        /**
         * 车辆所有人
         */
        private String owner;
        /**
         * 地址
         */
        private String address;

        /**
         * 当前行驶里程
         */
        private String curing_quality;
        /**
         * 年检有效期
         */
        private String test_valid;

        /**
         * 核载人数
         */
        private String person_number;

        /**
         * 年检记录
         */
        private String test_record;

        /**
         * 车辆类型
         * 小型普通客车
         * 小型越野客车
         */
        private String vehicle_type;
        /**
         * 注册时间
         */
        private String register_date;

        /**
         * 负载质量
         */
        private String load_quality;
        /**
         * 车牌
         */
        private String plate_no_second;

        /**
         * 档案编号
         */
        private String file_number;
        /**
         * 发动机编号
         */
        private String engine_no;
        /**
         * 发证日期 yyyy-MM-dd
         */
        private String issue_date;
        /**
         * 车辆长宽高
         */
        private String size;

        private String tow_quality;
        /**
         * 车牌
         */
        private String plate_no;

        /**
         * 使用类型
         * 非营运
         * 营运
         */
        private String use_character;

        /**
         * 车辆品牌
         */
        private String model;

        /**
         * 车架编号
         */
        private String vin;
        /**
         * 整车质量
         */
        private String total_quality;
        /**
         * 备注
         */
        private String remarks;
    }

    @Data
    public static class CarLicenseBackImageInfo {
        /**
         * 宽度
         */
        private String pixelHeight;

        /**
         * 长度
         */
        private String pixelWidth;

        /**
         * 创建时间
         * yyyy-MM-dd hh:mm:ss
         */
        private String creationDate;
    }

    @Data
    public static class CarLicenseFrontImageInfo {
        /**
         * 宽度
         */
        private String pixelHeight;

        /**
         * 长度
         */
        private String pixelWidth;

        /**
         * 创建时间
         * yyyy-MM-dd hh:mm:ss
         */
        private String creationDate;
    }

    @Data
    public static class ImageInfo {
        /**
         * 影像地址带下划线
         */
        private String imgId;

        /**
         * 影像类型
         * VEHICLE_LICENSE_FRONT 驾驶证正面
         * VEHICLE_LICENSE_BACK 驾驶证反面
         * HOUSE_LICENSE 房产证
         */
        private String imgType;
    }
}
