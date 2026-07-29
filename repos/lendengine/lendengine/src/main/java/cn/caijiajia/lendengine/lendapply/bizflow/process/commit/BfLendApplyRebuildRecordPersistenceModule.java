package cn.caijiajia.lendengine.lendapply.bizflow.process.commit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry.base.BfLendApplyRecordPersistenceCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyRebuildRepository;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyExtFieldConstants;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author handian
 * @Date 2021/11/18 16:17
 * @Description:
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_REBUILD_RECORD_PERSISTENCE)
public class BfLendApplyRebuildRecordPersistenceModule extends BfLendApplyRecordPersistenceCommonModule {

    @Autowired
    private LendApplyRebuildRepository lendApplyRebuildRepository;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApply oldLendApply = lendApplyRebuildRepository.queryLendApplyByParentBizSerial(context.getLendApplyBo().getParentBizSerial());
        String lendRecordBizSerial = oldLendApply.getExtField() == null ? null : (String) oldLendApply.getExtField().get(LendApplyExtFieldConstants.KEY_LEND_RECORD_BIZ_SERIAL);
        if (StringUtils.isBlank(lendRecordBizSerial)) {
            lendRecordBizSerial = context.getLendApplyBo().fetchLendRecordDataBo().getBizSerial();
        }
        LendRecord oldLendRecord = lendApplyRebuildRepository.queryRecordByOrderNo(lendRecordBizSerial);
        oldLendRecord.setLendStatus(LendStatus.lendFailed);
        String lendResultReason = "重建订单持久化时置失败";
        LendApplyBo oldLendApplyBo = JSONObject.parseObject(oldLendRecord.getLendSnapshot(), LendApplyBo.class);
        if (BizFlowFieldGetter.loanAuditRejected(oldLendApplyBo)) {
            oldLendApply.setApplyStatus(LendApplyStatus.rejected);
            lendResultReason = oldLendApplyBo.getLendResultReason();
        } else {
            oldLendApply.setApplyStatus(LendApplyStatus.lendFailed);
        }
        LendApply lendApply = super.buildLendApply(context.getInput(), context.getLendApplyBo());
        String finalLendResultReason = lendResultReason;
        return super.doPersistence(processContext, context, () -> lendApplyRebuildRepository.makeOldFailureAndSaveNew(oldLendApply, oldLendRecord, finalLendResultReason, lendApply));
    }
}
