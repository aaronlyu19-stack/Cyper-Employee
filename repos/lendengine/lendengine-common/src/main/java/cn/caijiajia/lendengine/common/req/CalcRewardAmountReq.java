package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 返现红包
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalcRewardAmountReq {

    //借款利率
    private BigDecimal lendFeeRate;

    //利息
    private Integer fee;

    //年华利率
    private BigDecimal customerIRR;

}
