package cn.caijiajia.feecalculator.common.resp.repay;

import cn.caijiajia.feecalculator.common.bo.ReserveOrderBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author zhangxin
 * @date 2020-06-08 14:09
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("还款冲销试算入参")
public class RepayReserveResp {

    @ApiModelProperty("冲销流水号")
    private String revokeBizOrderId;

    @ApiModelProperty("还款流水号")
    private String extBizOrderId;

    @ApiModelProperty("还款冲销金额")
    private Integer amount;

    @ApiModelProperty("还款冲销明细")
    private List<ReserveOrderBo> incomeOrderRevokeTrial;




}
