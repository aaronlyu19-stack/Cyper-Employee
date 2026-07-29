package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.RebuildOrderBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author handian
 * @Date 2021/11/16 17:05
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ApiModel(description = "重建订单查询结果请求")
public class QueryRebuildOrderResp {

    @ApiModelProperty(value = "订单信息列表")
    List<RebuildOrderBo> rebuildOrderBos;
}
