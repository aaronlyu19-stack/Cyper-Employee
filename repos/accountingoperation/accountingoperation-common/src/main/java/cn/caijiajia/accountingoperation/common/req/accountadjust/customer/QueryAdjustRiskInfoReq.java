package cn.caijiajia.accountingoperation.common.req.accountadjust.customer;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @description: 经办当月调整信息-查询req
 * @author: xiajiyun
 * @createDate: 2022-11-07 4:28 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryAdjustRiskInfoReq implements Serializable {

    private static final long serialVersionUID = -2882940248996378292L;

    @ApiModelProperty(value = "经办id")
    @NotNull(message = "经办id不能为空")
    private Long handledId;

    @ApiModelProperty(value = "可减免客户数量")
    @NotNull(message = "可减免客户数量不能为空")
    private Integer canAdjustNum;

    @ApiModelProperty(value = "可减免额度")
    @NotNull(message = "可减免额度不能为空")
    private Integer canAdjustAmount;

    @ApiModelProperty(value = "客户uid")
    private String uid;

}
