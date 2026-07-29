package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.processor.lend.BaseLendSubmitAsyncProcess;
import cn.caijiajia.channelcoreapi.processor.lend.LendSubmitContext;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;

@Service
public class ZhxLendCardSaveProcess extends BaseLendSubmitAsyncProcess{
	@Autowired
	private LendSubmitService lendSubmitService;
	@Override
	public String getName() {
		return "客户卡信息保存";
	}

	@Override
	public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
		super.loadIfAbsent(lendSubmitContext);
		final LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
		lendSubmitService.pushCard(lendSubmitBO);
		return createSuccessProcessResult();
	}

}
