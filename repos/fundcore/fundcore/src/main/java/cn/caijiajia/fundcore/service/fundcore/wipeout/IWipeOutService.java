package cn.caijiajia.fundcore.service.fundcore.wipeout;

import cn.caijiajia.fundcore.bo.common.WipeOutResult;
import cn.caijiajia.fundcore.bo.trans.IWipeOutTransBo;

/**
 * 抹账服务类接口
 *
 * @Author wangjingyuan
 * @Date 2019-09-20 09:49
 * @Version 1.0
 **/
public interface IWipeOutService {

    /**
     * 订单是否可抹账
     *
     * @param bank
     * @param orderNo
     * @return
     */
    Boolean canWipeOut(String bank, String orderNo);

    /**
     * 抹账处理
     *
     * @param transBo
     * @return
     */
    WipeOutResult handle(IWipeOutTransBo transBo);

    /**
     * 抹账查询
     *
     * @param wipeOutTransBo
     * @return
     */
    WipeOutResult query(IWipeOutTransBo wipeOutTransBo);
}
