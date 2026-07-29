package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.common.preloan.PendingLendRequestBo;
import cn.caijiajia.lendengine.common.preloan.PreLendExecutionReq;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.service.prelend.BizFlowPreLendService;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.riskbizcore.common.constant.AuditStatusEnum;
import cn.caijiajia.riskbizcore.common.constant.LimitChangeStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.*;

/**
 * 预借款-放款基本校验
 *
 * @author gyk
 * @date 2022/4/17 04:54 PM
 */
@Slf4j
@Service
public class P3BaseCheckProcess extends BizFlowPreLendService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;

    @Autowired
    private PreLoanManageService preLoanManageService;


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public ProcessResult dealProcess(ProcessContext<PreLoanProcessContext> context) {
        // 获取请求和授信状态
        PreLendExecutionReq req = context.getRequestParam().getPreLendExecutionReq();
        String auditStatus = context.getRequestParam().getAuditStatus();
        PendingLendRequest pendingLendRequest = pendingLendRequestService.queryInitPreLoanInfo(req.getUid(), req.getLendType());

        // 预借款方案为空校验
        if (pendingLendRequest == null) {
            throw ExceptionUtils.newClientException(PRE_LOAN_ORDER_NO_EMPTY);
        }
        //判断是否是额度重审后预借款用户
        if (preLoanManageService.notLimitReviewPreLoan(req)) {
            //如果非额度重审后预借款用户
            handleNonReviewUserByAuditResult(req, auditStatus);
        } else {
            //如果是额度重审后预借款用户
            handleReviewUserByAuditResult(req, auditStatus);
        }

        // 借款方案放入上下文
        PendingLendRequestBo pendingLendRequestBo = new PendingLendRequestBo();
        modelMapper.map(pendingLendRequest, pendingLendRequestBo);
        context.getRequestParam().setPendingLendRequestBo(pendingLendRequestBo);
        return createSuccessProcessResult();
    }

    /**
     * 根据非额度重审用户的审核情况进行处理
     *
     * @param req         预借款放款请求对象
     * @param auditStatus 审核状态
     * @throws CjjClientException 如果预借款请求被拒绝或未接受
     */
    private void handleNonReviewUserByAuditResult(PreLendExecutionReq req, String auditStatus) throws CjjClientException {
        // 审核被拒校验
        if (AuditStatusEnum.DENIED.name().equals(auditStatus)) {
            preLoanManageService.dealPreLoanDenied(req.getUid(), req.getLoanLifeToken());
            throw ExceptionUtils.newClientException(PRE_LOAN_DENIED_ERROR);
        }
        // 非授信成功校验，不更新request表是因后续等风险授信消息
        if (BooleanUtils.isNotTrue(AuditStatusEnum.ACCEPTED.name().equals(auditStatus))) {
            throw ExceptionUtils.newClientException(PRE_LOAN_NOT_ACCEPTED_ERROR);
        }
    }

    /**
     * 根据额度重审用户的审核情况进行处理
     *
     * @param req         预借款放款请求对象
     * @param auditStatus 审核状态
     * @throws CjjClientException 如果预借款请求被拒绝或未接受
     */
    private void handleReviewUserByAuditResult(PreLendExecutionReq req, String auditStatus) throws CjjClientException {
        // 额度重审结果被拒处理
        if (LimitChangeStatusEnum.V_ERROR.name().equals(auditStatus) || LimitChangeStatusEnum.ERROR.name().equals(auditStatus)) {
            preLoanManageService.dealPreLoanDenied(req.getUid(), req.getLoanLifeToken());
            throw ExceptionUtils.newClientException(PRE_LOAN_DENIED_ERROR);
        }
        // 额度重审结果未成功处理,等待异步消息riskbizcore.exchange.adjustAuditResult
        if (BooleanUtils.isNotTrue(LimitChangeStatusEnum.SUCCESS.name().equals(auditStatus))) {
            throw ExceptionUtils.newClientException(PRE_LOAN_NOT_ACCEPTED_ERROR);
        }
    }
}
