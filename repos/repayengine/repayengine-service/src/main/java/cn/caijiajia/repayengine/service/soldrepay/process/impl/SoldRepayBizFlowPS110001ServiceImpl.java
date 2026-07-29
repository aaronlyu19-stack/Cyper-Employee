package cn.caijiajia.repayengine.service.soldrepay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.req.SoldRepaySubmitReq;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.SoldRepayFlowContext;
import cn.caijiajia.repayengine.repository.SoldRepayApplyRepository;
import cn.caijiajia.repayengine.repository.dto.SoldRepaySuccessStatistics;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import java.util.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * PS110001: 出让订单还款参数校验节点
 *
 * @author Claude Code
 * @date 2026-03-13
 */
@Slf4j
@Service(BizFlowConstants.SOLD_REPAY_APPLY_PROCESS_NODE_PS110001)
public class SoldRepayBizFlowPS110001ServiceImpl extends BaseBizFlowProcess<SoldRepayFlowContext> {

    @Autowired
    private SoldRepayApplyRepository soldRepayApplyRepository;

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<SoldRepayFlowContext> processContext, SoldRepayFlowContext soldRepayFlowContext) {
        SoldRepaySubmitReq req = soldRepayFlowContext.getReq();

        try {
            // 1. 校验 bizCode 非空(已在 @NotBlank 注解中校验)
            if (StringUtils.isBlank(req.getBizCode())) {
                throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "受让方机构Code不能为空");
            }

            // 2. 校验订单是否存在
            List<StageOrderWrapper> orderList = loanCoreQueryService.listStageOrderWrapper(
                    req.getUid(), Lists.newArrayList(req.getOrderNo()),
                    null, ContractQueryRangeEnum.LOAN.getRange(), null, null, null);
            if (CollectionUtils.isEmpty(orderList)) {
                throw REExceptionUtils.newClientExceptionWithDevMsg(
                        ErrorCode.REQUEST_ERROR,
                        String.format("订单不存在, uid=%s, orderNo=%s", req.getUid(), req.getOrderNo())
                );
            }

            // 3. 校验金额范围
            Integer minAmount = configs.getSoldOrderRepayConfig().getMinRepayAmount();
            if (req.getRepayAmount() < minAmount) {
                throw REExceptionUtils.newClientExceptionWithDevMsg(
                        ErrorCode.REQUEST_ERROR,
                        String.format("还款金额不能小于%d", minAmount)
                );
            }

            // 4. 如传 remainTotalAmount,则校验: repayAmount + 出让后累计成功金额 ≤ remainTotalAmount
            if (req.getRemainTotalAmount() != null) {
                // 查询该订单出让后的累计成功还款金额
                SoldRepaySuccessStatistics statistics = soldRepayApplyRepository.sumSuccessAmountByUidAndOrderNo(
                        req.getUid(),
                        req.getOrderNo()
                );
                long totalSuccessAmount = statistics != null && statistics.getTotalAmount() != null ? statistics.getTotalAmount() : 0L;

                long totalAmount = req.getRepayAmount() + totalSuccessAmount;
                if (totalAmount > req.getRemainTotalAmount()) {
                    throw REExceptionUtils.newClientExceptionWithDevMsg(
                            ErrorCode.REQUEST_ERROR,
                            String.format("还款金额超限:当前还款%d分+累计成功%d分=%d分 > 剩余待还%d分",
                                    req.getRepayAmount(), totalSuccessAmount, totalAmount, req.getRemainTotalAmount())
                    );
                }
            }

            return createSuccessProcessResult();

        } catch (Exception e) {
            log.error("[PS110001] 参数校验失败, uid={}, bizSerial={}", req.getUid(), req.getBizSerial(), e);
            if (e instanceof CjjClientException) {
                CjjClientException ce = ((CjjClientException) e);
                return createErrorProcessResult(StringUtils.defaultIfBlank(ce.getDeveloperMessage(), ce.getMessage()));
            }
            return createErrorProcessResult(e.getMessage());
        }
    }

    @Override
    public String getName() {
        return BizFlowConstants.SOLD_REPAY_APPLY_PROCESS_NODE_PS110001;
    }
}