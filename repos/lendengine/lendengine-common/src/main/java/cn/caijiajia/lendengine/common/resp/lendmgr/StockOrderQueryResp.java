package cn.caijiajia.lendengine.common.resp.lendmgr;

import cn.caijiajia.lendengine.common.bo.lendmgr.TotalStockOrderDataBo;
import cn.caijiajia.lendengine.common.bo.lendmgr.TotalStockOrderDataByBankBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.common.resp<br>
 * Date: 2020-04-13<br>
 * Time: 11:06<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("积压订单摩卡查询返回")
public class StockOrderQueryResp {

    @ApiModelProperty(value = "总积压数据")
    private TotalStockOrderDataBo totalStockOrderDataBo;

    @ApiModelProperty(value = "积压订单报表")
    private List<TotalStockOrderDataByBankBo> totalStockOrderDataByBankBos;

}
