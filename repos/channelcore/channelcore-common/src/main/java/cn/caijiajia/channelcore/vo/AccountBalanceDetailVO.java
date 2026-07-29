package cn.caijiajia.channelcore.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @author xiayu
 */
@NoArgsConstructor
@Data
@ApiModel("额度明细对象")
public class AccountBalanceDetailVO implements Serializable {

    private static final long serialVersionUID = 6240361962173287789L;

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
    private String userGroup;

    @ApiModelProperty("用户等级")
    private String userLevel;
}