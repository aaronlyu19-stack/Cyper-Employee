package cn.caijiajia.lendengine.common.resp.lendmgr;

import cn.caijiajia.lendengine.common.bo.lendmgr.StockOrderDetailBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.common.resp.lendmgr<br>
 * Date: 2020-04-13<br>
 * Time: 11:23<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("积压订单详情摩卡查询返回")
public class StockOrderDetailResp {

    @ApiModelProperty(value = "积压订单详情列表")
    private List<StockOrderDetailBo> stockOrderDetailBos;

    @ApiModelProperty(value = "总行数")
    private Long totalCnt;
}
