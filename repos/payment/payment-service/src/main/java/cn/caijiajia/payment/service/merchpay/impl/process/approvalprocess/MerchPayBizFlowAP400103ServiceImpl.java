package cn.caijiajia.payment.service.merchpay.impl.process.approvalprocess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.ApprovalProcessInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.repository.manager.master.BpmRepository;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.trade.common.bpm.constant.TaskStatusEnum;
import cn.caijiajia.trade.common.bpm.domain.BpmTransWithBLOBs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 审批结果查询
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_APPROVAL_PROCESS_NODE_400103)
public class MerchPayBizFlowAP400103ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private BpmRepository bpmRepository;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        ApprovalProcessInfoBo approvalProcessInfoBoFullParam = merchPayApplyContext.getApprovalProcessInfoBoFullParam();

        if (!approvalProcessInfoBoFullParam.getNeedApproval()) {
            // 不需要审批，审批结果为成功
            approvalProcessInfoBoFullParam.setTaskStatusEnum(TaskStatusEnum.STATUS_APPROVED);
            return createSuccessProcessResult();
        }

        // bpm 单号
        String orderNo = approvalProcessInfoBoFullParam.getOrderNo();
        BpmTransWithBLOBs bpmTransBoDB = bpmRepository.getOrderNo(orderNo);

        if (Objects.isNull(bpmTransBoDB)) {
            return createPausedProcessResult("bpm_trans 数据异常");
        }

        String bpmStatus = bpmTransBoDB.getBpmStatus();
        if (StringUtils.isBlank(bpmStatus)
                || !ApprovalProcessInfoBo.isFinalStatus(bpmStatus)) {
            return createPausedProcessResult("审批结果待查询");
        }

        approvalProcessInfoBoFullParam.setTaskStatusEnum(TaskStatusEnum.valueOf(bpmStatus));
        return createSuccessProcessResult();
    }
}
