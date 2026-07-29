package cn.caijiajia.customercenter.base.resp.customer;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 客户信息
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerChannelDto {
    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private String uid;
    /**
     * 客户ID
     */
    @ApiModelProperty("客户ID")
    private String customerNo;
    /**
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    @ApiModelProperty("渠道")
    private String channel;
    /**
     * 渠道给的手机号，可能是空
     */
    @ApiModelProperty("渠道给的手机号，可能是空")
    private String mobile;
    /**
     * 人脸id列表3~4张,多张用英文逗号分隔
     */
    @ApiModelProperty("人脸id列表3~4张,多张用英文逗号分隔")
    private String faceIds;
    /**
     * 证件最新正面影像id
     */
    @ApiModelProperty("渠道证件正面影像id")
    private String certificateFrontId;
    /**
     * 证件最新反面影像id
     */
    @ApiModelProperty("渠道证件反面影像id")
    private String certificateBackId;
    /**
     * 婚姻状态：未婚、已婚、其他
     */
    @ApiModelProperty("婚姻状态：未婚、已婚、其他")
    private String marriage;

    /**
     * 收入下限，单位元
     */
    @ApiModelProperty("收入下限，单位元")
    private Integer incomeLowerLimit;

    /**
     * 收入上限，单位元
     */
    @ApiModelProperty("收入上限，单位元")
    private Integer incomeUpperLimit;
    /**
     * 邮箱账号
     */
    @ApiModelProperty("邮箱账号")
    private String email;
    /**
     * 微信帐号
     */
    @ApiModelProperty("微信账号")
    private String wechatAccount;
    /**
     * 支付宝账号
     */
    @ApiModelProperty("支付宝账号")
    private String alipayAccount;
    /**
     * 渠道给的地址
     */
    @ApiModelProperty("渠道给的地址")
    private String detailAddress;
    /**
     * LBS（省）
     */
    @ApiModelProperty("省")
    private String province;
    /**
     * LBS（城市）
     */
    @ApiModelProperty("市")
    private String city;
    /**
     * LBS（地区）
     */
    @ApiModelProperty("区")
    private String countryTown;
    /**
     * LBS（经度）
     */
    @ApiModelProperty("经度")
    private String longitude;
    /**
     * LBS（纬度）
     */
    @ApiModelProperty("纬度")
    private String latitude;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

    @ApiModelProperty("更新时间")
    private Date createdAt;

}
