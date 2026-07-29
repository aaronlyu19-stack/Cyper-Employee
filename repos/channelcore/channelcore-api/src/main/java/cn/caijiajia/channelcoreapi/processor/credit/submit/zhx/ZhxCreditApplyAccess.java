package cn.caijiajia.channelcoreapi.processor.credit.submit.zhx;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.credit.BaseAsyncCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;

@Service
public class ZhxCreditApplyAccess extends BaseAsyncCreditApplyProcess{
	@Autowired
	private CreditApplyService creditApplyService;
	 
	@Override
	public String getName() {
		return "进件准入";
	}

	@Override
	public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
		// 进件业务对象检查
        super.loadCheck(creditApplyContext);
		final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
		final AccessBO accessBO = creditApplyContext.getAccessBO();
		this.setAccessResult(creditApplyBO, creditApplyService.applyAccess(accessBO, creditApplyBO, creditApplyContext));
		processContext.getFacts().put(BizFactConstant.RD_CREDIT_APPLY_ACCESS_STATUS.getCode(),
				AccessStatus.ACCEPTED.equals(accessBO.getAccessStatus())?
						 Indicator.Y.name():Indicator.N.name());
		creditApplyService.updateApplyRecord(creditApplyBO);
		return AccessStatus.ACCEPTED.equals(accessBO.getAccessStatus())?
				createPausedProcessResult(CreditApplyStatus.PROCESSING.getMessage()):
				createSuccessProcessResult();
	}
	
	@Override
    protected ProcessResult idempotent(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        super.loadCheck(creditApplyContext);
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        if (creditApplyBO != null && creditApplyBO.getCreditApplyStatus().getOrder() >= CreditApplyStatus.PROCESSING.getOrder()) {
            return createSuccessProcessResult();
        }
        return null;
    }
	
	/**
     * 转换进件出参
     *
     * @param creditApplyBO 进件入参
     * @param accessBO      撞库出参
     * @return CreditApplyOutBO
     */
    private void setAccessResult(CreditApplyBO creditApplyBO, AccessBO accessBO) {
        // 进件准入失败
        if (accessBO == null || !AccessStatus.ACCEPTED.equals(accessBO.getAccessStatus())) {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
            creditApplyBO.setCode(ResponseEnum.CREDIT_ACCESS_RISK_REJECT);
            creditApplyBO.setMsg(Optional.ofNullable(accessBO).map(AccessBO::getMsg).orElse(ResponseEnum.CREDIT_ACCESS_RISK_REJECT.getMsg()));
        } else { //进件准入成功转异步处理
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.PROCESSING);
            creditApplyBO.setMsg(CreditApplyStatus.PROCESSING.getMessage());
            creditApplyBO.setCode(ResponseEnum.SUCCESS);
        }
    }

}
