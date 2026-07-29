package cn.caijiajia.customercenter.base.resp.customer.property;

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
public class CustomerHouseDto {
    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private String uid;
    /**
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    @ApiModelProperty("渠道")
    private String channel;
    /**
     * 房产地址
     */
    @ApiModelProperty("房产地址")
    private String houseDetailAddress;
    /**
     * 房产属性：居住、金融、学区、户籍
     */
    @ApiModelProperty("房产属性：居住、金融、学区、户籍")
    private String houseProperty;
    /**
     * 产权：70、50
     */
    @ApiModelProperty("产权：70、50")
    private Integer housePeriod;
    /**
     * 产证影像id
     */
    @ApiModelProperty("产证影像id")
    private String licenseImgId;
    /**
     * 房产购买时间
     */
    @ApiModelProperty("房产购买时间")
    private Date purchaseDate;
}
