package cn.caijiajia.customercenter.base.req.customer.property;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 客户房产信息
 *
 * @author 黄士民
 * @date 2024/5/18 10:05
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerHouseInfoForm {


    @ApiModelProperty("房产地址")
    private String houseDetailAddress;

    @ApiModelProperty("房产属性：居住、金融、学区、户籍")
    private String houseProperty;

    @ApiModelProperty("产权：70、50")
    private Integer housePeriod;

    @ApiModelProperty("产证影像id")
    private String licenseImgId;

    @ApiModelProperty("房产购买时间")
    private Date purchaseDate;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;
}

