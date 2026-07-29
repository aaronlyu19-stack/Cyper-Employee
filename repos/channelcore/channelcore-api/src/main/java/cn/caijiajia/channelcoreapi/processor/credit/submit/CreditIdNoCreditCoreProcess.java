package cn.caijiajia.channelcoreapi.processor.credit.submit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyIdNoOcrBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyIdNoOcrBO.CreditApplyIdNoOcrStatus;
import cn.caijiajia.channelcoreapi.processor.credit.BaseAsyncCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;

@Service
public class CreditIdNoCreditCoreProcess extends BaseAsyncCreditApplyProcess{

	@Autowired
	private CreditApplyService creditApplyService;
	
	@Override
	public String getName() {
		return "身份证OCR解析";
	}

	@Override
	public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        super.loadCheck(creditApplyContext);
		final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
		if (Indicator.Y != creditApplyBO.getChannelOcrFlag() ) {
			return createSuccessProcessResult();
		}
		CreditConfig config = creditApplyContext.getCreditConfig();
		CreditApplyIdNoOcrBO idNoOcrBO = creditApplyService.dataCollectIdNoOCR(creditApplyBO);
		// 成功
		if (idNoOcrBO.getCollectStatus() == CreditApplyIdNoOcrStatus.SUCCESS) {
			processContext.getFacts().put(BizFactConstant.RD_CREDIT_APPLY_OCR_STATUS.getCode(),
					Indicator.Y.name());
			return createSuccessProcessResult();
		} 
		// 无效
		if (idNoOcrBO.getCollectStatus() == CreditApplyIdNoOcrStatus.PARAM_INVALID) {
			processContext.getFacts().put(BizFactConstant.RD_CREDIT_APPLY_OCR_STATUS.getCode(),
					Indicator.N.name());
		} 
		// 失败重试
		if (idNoOcrBO.getCollectStatus() == CreditApplyIdNoOcrStatus.FAIL &&
				config.getIdNoOcrParseRunMax() > idNoOcrBO.getIdNoOcrParseRunNum()) {
			return createPausedProcessResult(idNoOcrBO.getMsg());
		} else {
			//轮询到最大次数后进件修改提交失败
			processContext.getFacts().put(BizFactConstant.RD_CREDIT_APPLY_OCR_STATUS.getCode(),
					Indicator.N.name());
		}
		creditApplyBO.setCreditApplyStatus(CreditApplyStatus.DENIED).setMsg(idNoOcrBO.getMsg()).setCode(ResponseEnum.PARAM_ERROR);
		creditApplyService.updateApplyRecord(creditApplyBO);
		return createSuccessProcessResult();
	}
	
	@Override
	protected ProcessResult idempotent(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
		super.loadCheck(creditApplyContext);
		final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        if (creditApplyBO != null && creditApplyBO.getIdNoOcrParseSuccess() == Indicator.Y) {
            return createSuccessProcessResult();
        }
        return null;
	}

}
