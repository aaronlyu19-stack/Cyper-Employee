package cn.caijiajia.customercenter.customer.po;


import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户名下车辆信息表
 *
 * @author 林选伟
 * @date 2024/4/23 14:43
 */
@Getter
@Setter
@Table(name = "customer_vehicle_info")
public class CustomerVehicleInfo {
    /**
     * 主键自增ID
     */
    @Id
    private Long id;
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 客户ID
     */
    private String customerNo;
    /**
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    private String channel;
    /**
     * 所有人姓名
     */
    private String ownerName;
    /**
     * 行驶证地址
     */
    private String drivingLicenseAddress;
    /**
     * 车辆类型
     */
    private String vehicleType;
    /**
     * 使用性质
     */
    private String useCharacter;
    /**
     * 车牌品牌
     */
    private String vehicleModel;
    /**
     * 车辆识别码
     */
    private String vehicleIdentificationNumber;
    /**
     * 车牌号
     */
    private String vehicleNo;
    /**
     * 发动机号码
     */
    private String engineNo;
    /**
     * 行驶里程
     */
    private Integer mile;
    /**
     * 行驶证注册时间
     */
    private Date registerDate;
    /**
     * 车辆价值：买入价格（分）
     */
    private Integer vehicleValue;

    /**
     * 驾驶证发证日期
     */
    private String issueDate;

    /**
     * 校验有效期至
     */
    private String testValid;

    /**
     * 检验记录
     */
    private String testRecord;

    /**
     * 驾驶证档案编号
     */
    private String fileNumber;

    /**
     * 驾照类型
     */
    private String personNumber;

    /**
     * 备注
     */
    private String remarks;
    /**
     * 行驶证首页影像id
     */
    private String licenseImgFrontId;
    /**
     * 行驶证尾页影像id
     */
    private String licenseImgBackId;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
