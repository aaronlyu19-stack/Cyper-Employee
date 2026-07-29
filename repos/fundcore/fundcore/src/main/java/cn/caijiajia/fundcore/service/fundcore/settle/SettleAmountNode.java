package cn.caijiajia.fundcore.service.fundcore.settle;

import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;
import org.springframework.beans.factory.InitializingBean;


/**
 * 相关实现对于方法
 */
public interface SettleAmountNode  extends SettleAmountService {
    default void getFundCanSettleAmount(FundCanSettleResp fundCanSettleResp, FundCanSettleReq fundCanSettleReq){

    };

    default void register(SettleAmountGroup settleAmountGroup){
        settleAmountGroup.register(this);
    };

    @Override
    default FundCanSettleResp getFundCanSettleAmount(FundCanSettleReq fundCanSettleReq) {
       return null;
    }
}
