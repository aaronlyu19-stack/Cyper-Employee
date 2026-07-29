package cn.caijiajia.channelcoreapi.processor.lend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;

@Service
public class LendApplyPushCreditDataProcess extends BaseLendSubmitAsyncProcess{
	@Autowired
	private LendSubmitService lendSubmitService;
	
	@Override
	public String getName() {
		return "借款资信信息保存";
	}

	@Override
	public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
	    loadIfAbsent(lendSubmitContext);
		final LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
		lendSubmitService.pushData(lendSubmitBO);
		return createSuccessProcessResult();
	}

}
