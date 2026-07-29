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
public class CustomerMobileDto {
    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private String uid;
    /**
     * 渠道
     */
    @ApiModelProperty("渠道")
    private String channel;
    /**
     * 号码ID
     */
    @ApiModelProperty("号码ID")
    private String mobileId;
    /**
     * 客户电话
     */
    @ApiModelProperty("客户电话")
    private String mobile;
    /**
     * 号码类型:常用手机、单位座机、备用号码、家庭号码
     */
    @ApiModelProperty("号码类型:常用手机、单位座机、备用号码、家庭号码")
    private String mobileType;

    private Date createdAt;

    private Date updatedAt;
}
