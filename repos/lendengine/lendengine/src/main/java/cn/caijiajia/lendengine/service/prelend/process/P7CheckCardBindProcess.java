package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.PreLoanConstant;
import cn.caijiajia.lendengine.common.preloan.PendingLendRequestBo;
import cn.caijiajia.lendengine.common.preloan.PreLoanFailReason;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.common.preloan.PreLendExecutionReq;
import cn.caijiajia.lendengine.service.prelend.BizFlowPreLendService;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.PRE_LOAN_CARD_UNBIND_ERROR;

/**
 * 预借款-解绑卡校验
 *
 * @author gyk
 * @date 2022/4/22 03:06 PM
 */
@Slf4j
@Service
public class P7CheckCardBindProcess extends BizFlowPreLendService {

    @Autowired
    private PreLoanManageService preLoanManageService;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public ProcessResult dealProcess(ProcessContext<PreLoanProcessContext> context) {
        // 获取请求参数中的预确认信息和待处理的借款请求信息
        PreLendExecutionReq req = context.getRequestParam().getPreLendExecutionReq();
        PendingLendRequestBo pendingLendRequestBo = context.getRequestParam().getPendingLendRequestBo();
        if (preLoanManageService.cardHasUnbind(pendingLendRequestBo.getLendCardId(), pendingLendRequestBo.getRepayCardId(), req.getUid())) {
            // 记录预贷款失败信息，原因为解绑卡校验
            preLoanManageService.preLoanFailedWithReason(req.getUid(), req.getLoanLifeToken(),
                    pendingLendRequestBo.getId(), null, PreLoanFailReason.FAILED_BY_CARD_UNBIND,
                    PreLoanConstant.PRE_LOAN_CARD_UNBIND_ERROR_CODE,
                    PreLoanConstant.PRE_LOAN_CARD_UNBIND_ERROR_MESSAGE);
            throw ExceptionUtils.newClientException(PRE_LOAN_CARD_UNBIND_ERROR);
        }
        // 返回成功处理结果
        return createSuccessProcessResult();
    }

}
