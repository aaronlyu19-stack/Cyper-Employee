package cn.caijiajia.hbloandeal.common.bo.repay.minotor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还款列表获取数展示
 *
 * @author 刘豪
 * @date 2023/3/10 15:19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayListNumberBo {

    /**
     * 是否有还享花订单
     */
    private int haveEnjoyPay = 0;

    /**
     * 是否有账期订单
     */
    private int haveStageOrder = 0;
}
