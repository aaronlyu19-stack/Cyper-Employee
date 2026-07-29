package cn.caijiajia.channelcoreapi.processor.credit.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.processor.credit.BaseAsyncCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 进件影像件
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class CreditApplyImage extends BaseAsyncCreditApplyProcess {

    @Autowired
    private CreditApplyService creditApplyService;

    /**
     * 1.渠道未传位置信息调用资信根据用户地址获取LBS信息
     * 2.影像件上传
     *
     * @param processContext     业务上下文
     * @param creditApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        // 进件业务对象检查
        super.loadCheck(creditApplyContext);
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        creditApplyService.doImageData(creditApplyBO, creditApplyContext.getCreditConfig());
        creditApplyService.doAsyncImageFiles(processContext, creditApplyContext);
        return createSuccessProcessResult();
    }

    @Override
    protected boolean retryOnException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext, Exception exception) {
        if (exception instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) exception;
            // 一身份证多手机号用户，实名认证异常 or 用户修改手机号异常 不重试
            if (apiBizException.getErrorCode() == ResponseEnum.USER_REAL_NAME_ERROR.getCode()
                    || apiBizException.getErrorCode() == ResponseEnum.USER_CHANGE_MOBILE_ERROR.getCode()) {
                return false;
            }
        }
        return super.retryOnException(processContext, creditApplyContext, exception);
    }

    @Override
    public String getName() {
        return "进件影像件";
    }
}
