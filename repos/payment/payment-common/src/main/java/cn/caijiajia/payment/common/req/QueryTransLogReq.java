package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.req.paging.BasePagingReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "查询交易记录")
public class QueryTransLogReq extends BasePagingReq {

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("交易开始日期")
    @NotNull(message = "交易日期开始时间不能为空")
    private Date createdAtBegin;

    @ApiModelProperty("交易结束日期")
    @NotNull(message = "交易日期结束时间不能为空")
    private Date createdAtEnd;

    @ApiModelProperty("商户号")
    private String merchId;

    @ApiModelProperty("交易类型")
    private String transType;

    @ApiModelProperty("交易结果")
    private String result;

    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @ApiModelProperty("支付流水号")
    private String merchSerial;
}
