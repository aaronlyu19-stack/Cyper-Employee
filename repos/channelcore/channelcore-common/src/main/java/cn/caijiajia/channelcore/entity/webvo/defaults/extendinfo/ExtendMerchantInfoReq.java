package cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

/**
 * 渠道扩展商户信息
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("渠道扩展商户信息")
public class ExtendMerchantInfoReq implements Serializable {

    private static final long serialVersionUID = 6941104601203088351L;
    /**
     * 商户ID
     */
    @JSONField(name = "merchant_id")
    @ApiModelProperty("商户ID")
    private String merchantId;
    /**
     * 商户名称
     */
    @JSONField(name = "merchant_name")
    @ApiModelProperty("商户名称")
    private String merchantName;
    /**
     * 商户地址-省
     */
    @JSONField(name = "merchant_address_pro")
    @ApiModelProperty("商户地址-省")
    private String merchantAddressPro;
    /**
     * 商户地址-市
     */
    @JSONField(name = "merchant_address_city")
    @ApiModelProperty("商户地址-市")
    private String merchantAddressCity;
    /**
     * 商户地址-区
     */
    @JSONField(name = "merchant_address_area")
    @ApiModelProperty("商户地址-区")
    private String merchantAddressArea;
    /**
     * 商户地址-详细地址
     */
    @JSONField(name = "merchant_address_detail")
    @ApiModelProperty("商户地址-详细地址")
    private String merchantAddressDetail;
    /**
     * 商户GPS经度
     */
    @JSONField(name = "merchant_lat")
    @ApiModelProperty("商户GPS经度")
    private String merchantLat;
    /**
     * 商户GPS纬度
     */
    @JSONField(name = "merchant_lgt")
    @ApiModelProperty("商户GPS纬度")
    private String merchantLgt;
    /**
     * 商户最早营业日期
     */
    @JSONField(name = "merchant_business_earliest_date")
    @ApiModelProperty("商户最早营业日期")
    private Long businessEarliestDate;
    /**
     * 商户签约时间
     */
    @JSONField(name = "merchant_sign_date")
    @ApiModelProperty("商户签约时间")
    private Long merchantSignDate;
    /**
     * 商户等级
     */
    @JSONField(name = "merchant_level")
    @ApiModelProperty("商户等级")
    private String merchantLevel;
    /**
     * 商户处罚次数
     */
    @JSONField(name = "merchant_punish_number")
    @ApiModelProperty("商户处罚次数")
    private Integer merchantPunishNumber;
    /**
     * 营业员ID
     */
    @JSONField(name = "merchant_sales_man_id")
    @ApiModelProperty("营业员ID")
    private String salesManId;
    /**
     * 营业员入职日期
     */
    @JSONField(name = "merchant_sales_man_entry_date")
    @ApiModelProperty("营业员入职日期")
    private Long salesManEntryDate;
    /**
     * 营业员签约时间
     */
    @JSONField(name = "merchant_sales_man_sign_date")
    @ApiModelProperty("营业员签约时间")
    private Long salesManSignDate;
    /**
     * 营业员等级
     */
    @JSONField(name = "merchant_sales_man_level")
    @ApiModelProperty("营业员等级")
    private String salesManLevel;
    /**
     * 营业员岗位名称
     */
    @JSONField(name = "merchant_sales_man_post_name")
    @ApiModelProperty("营业员岗位名称")
    private String salesManPostName;
    /**
     * 营业员处罚次数
     */
    @JSONField(name = "merchant_sales_man_punish_number")
    @ApiModelProperty("营业员处罚次数")
    private Integer salesManPunishNumber;

}
