package cn.caijiajia.channelcoreapi.processor.credit.submit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.credit.BaseCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;

@Service
public class CreditApplyPushCreditData extends BaseCreditApplyProcess{

	@Autowired
	private CreditApplyService creditApplyService;
	
	@Override
	public String getName() {
		return "进件资信信息保存";
	}

	@Override
	public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
		// 进件业务对象检查
        super.loadCheck(creditApplyContext);
		final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
		creditApplyService.pushData(creditApplyBO);
		return createSuccessProcessResult();
	}

	@Override
	protected ProcessResult idempotent(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
		super.loadCheck(creditApplyContext);
		final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
		// 资信推送过就不用再次推送
		if (creditApplyBO.getPushCreditDataSuccess() == Indicator.Y) {
			return createSuccessProcessResult();
		}
        return null;
	}
}
