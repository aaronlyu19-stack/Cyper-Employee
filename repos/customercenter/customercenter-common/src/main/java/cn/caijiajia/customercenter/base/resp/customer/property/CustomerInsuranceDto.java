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
public class CustomerInsuranceDto {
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
     * 保单类型：寿险、意外保险
     */
    @ApiModelProperty("保单类型：寿险、意外保险")
    private String insuranceType;
    /**
     * 缴费金额(分)
     */
    @ApiModelProperty("缴费金额(分)")
    private Integer paymentAmountYearly;
    /**
     * 保单影像id
     */
    @ApiModelProperty("保单影像id")
    private String insuranceImgId;
    /**
     * 创建日期
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;
    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
