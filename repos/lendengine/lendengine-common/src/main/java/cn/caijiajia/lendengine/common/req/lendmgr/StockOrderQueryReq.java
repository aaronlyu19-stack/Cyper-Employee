package cn.caijiajia.lendengine.common.req.lendmgr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.common.req<br>
 * Date: 2020-04-13<br>
 * Time: 10:46<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("积压订单摩卡查询请求参数")
public class StockOrderQueryReq {

    @ApiModelProperty(value = "放款机构")
    private List<String> banks;

    @ApiModelProperty(value = "创建时间")
    private String createdDate;
}
