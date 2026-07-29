package cn.caijiajia.channelcoreapi.api.handler.lend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendGuaranteeLoanNotifyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendStatus;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendTradeengineService;

/**
 * <strong>融担放款结果通知</strong>
 *
 * 渠道通过放款通知接口进行入账操作
 * 
 * @author shaowei.duan
 * 
 */
@Service
public class LendGuaranteeLoanNotifyApiHandlerImpl implements IApiHandler<LendGuaranteeLoanNotifyReq, LendResultQueryResp> {
    @Autowired
    private LendTradeengineService lendTradeengineService;
    @Autowired
    private LockService lockService;
    
    @Override
    public String method() {
        return Method.GUARANTEE_LOAN_NOTIFY.getMethod();
    }

    @Override
    public LendResultQueryResp handle(LendGuaranteeLoanNotifyReq lendResultQueryReq) {
    	if (TeLendStatus.LENDING.name().equals(lendResultQueryReq.getLoanStatus().name())) {
    		return new LendResultQueryResp();
    	};
    	return lockService.lock(String.format(LockKey.LEND_LOANED_NOTIFY_LOCK_KEY, lendResultQueryReq.getChannel(), lendResultQueryReq.getChannelLoanId())
    			,()->{
    		boolean loanedNotifyStatus = lendTradeengineService.lendLoanedNotify(LendMapping.INSTANCE.convertToLendLoanedNotify(lendResultQueryReq));
    		// 渠道放款成功后入账操作
            return !loanedNotifyStatus? LendResultQueryResp.createResp(ResponseEnum.LEND_LOANED_FAIL) :
            	new LendResultQueryResp();
    	});
    }

    @Override
    public Class<LendGuaranteeLoanNotifyReq> requestClass() {
        return LendGuaranteeLoanNotifyReq.class;
    }
}
