package cn.caijiajia.fundcore.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author MJC
 * @create 2021/10/13
 * @desc 重资产 还款扩展金额字段
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeavyAssetRepayExtraAmountBo {


    /**
     * 资方扣款金额
     */
    private Long bankAmount;

    /**
     * 数禾保费
     */
    private Long shuheAmount;
}
