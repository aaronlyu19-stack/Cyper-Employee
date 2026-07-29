package cn.caijiajia.lendengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author gyk
 * @Date 2023/04/04 15:46
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("放款记录查询")
public class QueryLendRecordResp {

    @ApiModelProperty(value = "订单信息列表")
    private List<LendRecordResp> orderInfoBos;
}
