package cn.caijiajia.accountingoperation.common.req.negotiateRepayment;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 14:03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "协商还款查询请求体")
public class NegotiateRepayQueryRecordReq implements Serializable {

    private static final long serialVersionUID = 386464261511395268L;

    @ApiModelProperty("业务流水号")
    @JsonProperty
    private String bizSerial;

    @ApiModelProperty("用户id")
    @JsonProperty
    private String uid;

    @ApiModelProperty("订单号")
    @JsonProperty
    private String orderNo;

    @ApiModelProperty("每页条数")
    @JsonProperty
    private Integer pageSize = 10;

    @ApiModelProperty("页数")
    @JsonProperty
    private Integer pageNo = 1;
}
