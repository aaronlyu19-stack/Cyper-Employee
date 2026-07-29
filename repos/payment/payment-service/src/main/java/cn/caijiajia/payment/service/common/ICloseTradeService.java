package cn.caijiajia.payment.service.common;

import cn.caijiajia.payment.domain.bo.common.CloseTradeBo;
import cn.caijiajia.payment.domain.bo.common.CloseTradeResultBo;

/**
 * 关单服务
 *
 * @date 2021-09-30 14:32
 */
public interface ICloseTradeService {

    /**
     * 关单
     *
     * @param closeTradeBo
     * @return
     */
    CloseTradeResultBo closeTrade(CloseTradeBo closeTradeBo);

}
