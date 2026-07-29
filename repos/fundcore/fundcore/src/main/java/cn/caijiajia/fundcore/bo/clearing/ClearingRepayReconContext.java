package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清 还款对账上下文
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingRepayReconContext extends ClearingContext{

    /**
     * 还款对账信息
     */
    private ClearingRepayReconBo clearingRepayReconBo;

    /**
     * 是否累加
     */
    private boolean ifAccum = false;
}
