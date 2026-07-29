package cn.caijiajia.accountingoperation.common.req.accountadjust.customer;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @description: 客户维度调账-查询经办减免工单流水Req
 * @author: xiajiyun
 * @createDate: 2022-11-15 7:34 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SelectWorkOrderListReq implements Serializable {

    private static final long serialVersionUID = 4512477496799116756L;

    @ApiModelProperty("客户uid")
    @NotBlank(message = "客户uid不能为空")
    private String uid;

    @ApiModelProperty("工单创建时间-开始")
    @NotNull(message = "工单创建时间-开始, 不能为空")
    private Date startDate;

    @ApiModelProperty("工单创建时间-结束")
    @NotNull(message = "工单创建时间-结束, 不能为空")
    private Date endDate;


}
