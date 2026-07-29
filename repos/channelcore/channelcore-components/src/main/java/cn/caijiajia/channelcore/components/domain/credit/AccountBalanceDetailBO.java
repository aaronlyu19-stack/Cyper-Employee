package cn.caijiajia.channelcore.components.domain.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/9/30 10:26
 */
@NoArgsConstructor
@Setter
@Getter
@ApiModel("额度明细对象")
public class AccountBalanceDetailBO {


    @ApiModelProperty("产品")
    @NotBlank(message = "产品不能为空")
    private String product;

    /**
     * 授信额度
     */
    @ApiModelProperty("授信额度")
    @NotNull(message = "授信额度不能为空")
    private Integer limit;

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

    @ApiModelProperty("用户分组")
    @NotBlank(message = "用户分组不能为空")
    private String userGroup;

    @ApiModelProperty("用户等级")
    @NotBlank(message = "用户等级不能为空")
    private String userLevel;
}
