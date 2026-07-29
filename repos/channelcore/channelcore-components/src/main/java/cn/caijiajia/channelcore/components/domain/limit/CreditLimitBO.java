package cn.caijiajia.channelcore.components.domain.limit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/9/30 09:42
 */
@NoArgsConstructor
@Data
@ApiModel("授信额度对象")
public class CreditLimitBO implements Serializable {

    private static final long serialVersionUID = 7317100113636458352L;

    @ApiModelProperty("产品")
    private String product;

    /**
     * 授信额度
     */
    @ApiModelProperty("授信额度")
    private Integer limit;

    /**
     * 可用额度
     */
    @ApiModelProperty("可用额度")
    private Integer activeLimit;

    /**
     * 额度生效日期
     */
    @ApiModelProperty("额度生效日期")
    private Date effectiveDate;

    /**
     * 额度失效日期
     */
    @ApiModelProperty("额度失效日期")
    private Date expireDate;
}
