package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank.BfLendApplySwitchLendRecordModule;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplyRepository;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 轻资产预借款-授信轮询后处理
 *
 * @author: 郭永康
 * @date 2024-06-18 16:57
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_CREDIT_AUDIT_RESULT_POLLING_DEAL)
public class LendApplyCreditAuditResultPollingDeal extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private BfLendApplySwitchLendRecordModule switchLendRecordModule;

    @Autowired
    private FacadeLendApplySpecialRepository lendApplySpecialRepository;


    @Autowired
    private FacadeLendApplyRepository facadeLendApplyRepository;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBoOld = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBoNew = JSON.parseObject(JSON.toJSONString(lendApplyBoOld), LendApplyBo.class);
        // 跳出轻资产预借款授信流程，需要清除
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.PRE_LIGHT_LOAN);
        Boolean result = BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.LIGHT_POLLING_RESULT).orElse(Boolean.FALSE);
        // 轮询成功
        if (result) {
            switchLendRecord(input, lendApplyBoNew);
            context.setLendApplyBo(lendApplyBoNew);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.AMOUNT_LIMIT_CHECK_SUCCESS, Boolean.TRUE);
            return createSuccessProcessResult();
        }
        return createSuccessProcessResult();
    }

    private void switchLendRecord(LendApplyCommitInput input, LendApplyBo lendApplyBoNew) {
        // 更新 lendApplyBo里的LendRecordDataBo
        switchLendRecordModule.updateLendRecordDataBoForNextBank(input, lendApplyBoNew);
        // 更新 LendRecordDataBo里的cardId
        switchLendRecordModule.switchCard(lendApplyBoNew, input);
        // 更新 t_lend_apply 和 扩展表
        LendApply lendApply = facadeLendApplyRepository.getLendApply(input.getBizSerial(), false);
        lendApplySpecialRepository.updateLendApplyExtension(lendApply.getExtNo(), lendApplyBoNew.getExtField());
        lendApplySpecialRepository.updateLendApplyBank(input.getBizSerial(), lendApplyBoNew);
    }
}
