package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Size;
import java.util.List;

/**
 * @author GengZhuozhuo
 * @date 2019-04-17
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(description = "查询放款失败原因")
public class QueryLendFailReasonReq {

    @ApiModelProperty("订单号")
    @Size(min = 1, max = 300, message = "订单号数量必须在1-300之间")
    private List<String> orderNos;

}
