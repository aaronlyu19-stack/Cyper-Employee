package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.vo.RebateBillVo;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @description: 交易返现信息
 * @author: wuqingwu
 * @create: 2024/03/04 10:56
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryRebackInfoResp {

    @ApiModelProperty(value = "优惠返现数据")
    List<RebateBillVo> rebateBillVoList;

    @ApiModelProperty(value = "结清返现数据")
    List<RefundBillVo> refundBillVoList;
}
