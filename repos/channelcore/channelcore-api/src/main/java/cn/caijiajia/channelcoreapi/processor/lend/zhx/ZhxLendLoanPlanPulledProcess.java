package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendStatus;
import cn.caijiajia.channelcoreapi.domain.lend.LendLoanedNotifyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.processor.lend.BaseLendSubmitAsyncProcess;
import cn.caijiajia.channelcoreapi.processor.lend.LendSubmitContext;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendTradeengineService;

@Service
public class ZhxLendLoanPlanPulledProcess extends BaseLendSubmitAsyncProcess{
	@Autowired
    private LendTradeengineService lendTradeengineService;
    @Autowired
    private ChannelConfigService channelConfigService;
    
	@Override
	public String getName() {
		return "融担渠道放款检查";
	}

	@Override
	public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
	    loadIfAbsent(lendSubmitContext);
		LendConfig lendConfig = channelConfigService.getLendConfig(lendSubmitContext.getChannel());
		final String loanedResultPulledUrl = lendConfig.getLoanedResultPulledUrl();
		// 未配置放款结果查询接口,跳过
		if (StringUtils.isBlank(loanedResultPulledUrl)) {
			return createSuccessProcessResult();
		}
		LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
		LendLoanedNotifyBO notifyBO = lendTradeengineService
				                        .loanedResultPulled(lendSubmitBO,lendConfig);
		if (TeLendStatus.LENDING.name().equals(notifyBO.getLoanStatus())) {
			return createPausedProcessResult("渠道放款处理中");
		}
		boolean isNotifySuccess = lendTradeengineService.lendLoanedNotify(notifyBO);
		if (!isNotifySuccess) {
		    return createPausedProcessResult("通知TE入账失败");
		}
		return createSuccessProcessResult();
	}
	
	@Override
	protected boolean retryOnException(ProcessContext<LendSubmitContext> processContext,
	        LendSubmitContext lendSubmitContext, Exception exception) {
	    return true;
	}

}
