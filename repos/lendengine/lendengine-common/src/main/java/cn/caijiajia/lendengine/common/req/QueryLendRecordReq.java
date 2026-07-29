package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author gyk
 * @Date 2023/04/04 15:35
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryLendRecordReq {

    @ApiModelProperty(value = "订单号")
    private String orderNo;
}
