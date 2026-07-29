package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry.base;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowResponseUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.repository.util.LendApplyRebuildUtils;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;

/**
 * @author handian
 * @Date 2021/11/18 16:17
 * @Description:
 */
@Slf4j
public abstract class BfLendApplyRecordPersistenceCommonModule extends AbstractLendApplyCommitBizFlowService {

    public static final String CHANNEL = "channel";
    @Autowired
    protected FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    protected LendApply buildLendApply(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Time time = lendApplyBo.fetchTime();

        LendApply lendApply = new LendApply();
        lendApply.setLendType(BizFlowFieldGetter.lendType(input));
        lendApply.setApplyStatus(LendApplyStatus.init);
        lendApply.setStatusDesc(LendApplyStatus.init.getCaption());
        lendApply.setBizTypeTag(input.getBizTypeTag());
        lendApply.setUid(input.getUid());
        lendApply.setLendCardId(lendRecordDataBo.getLendCardId());
        lendApply.setRepayCardId(lendRecordDataBo.getRepayCardId());
        lendApply.setAssetProductId(lendRecordDataBo.getAssetId());
        lendApply.setAssetBank(lendRecordDataBo.getBank());
        lendApply.setStage(BizFlowFieldGetter.stage(input, lendApplyBo));
        lendApply.setLendPurpose(input.getLendPurpose());
        lendApply.setLendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        lendApply.setBizSerial(input.getBizSerial());
        //设置channel 字段到拓展字段
        lendApplyBo.getExtField().put(CHANNEL, lendApplyBo.getChannel());
        lendApply.setExtField(lendApplyBo.getExtField());
        if (BooleanUtils.isTrue(lendApplyBo.getPollingHold())) {
            LendApplyRebuildUtils.extendFiledPutRebuildInfo(lendApply, LendApplyRebuildUtils.REBUILD_LEND_FAILED);
        }
        if (StringUtils.isNotBlank(input.getLendLocationLabel())){
            LendApplyRebuildUtils.extendFiledPutLocation(lendApply,input.getLendLocationLabel());
        }
        lendApply.setParentBizSerial(BizFlowFieldGetter.parentBizSerial(input, lendApplyBo));
        lendApply.setLendApplyNo(lendApplyBo.getLendApplyNo());
        lendApply.setBizType(account.getBizType());
        lendApply.setApplyTime(time.getApplyTime());
        lendApply.setSource(LendSourceService.transferToAlias(lendApplyBo.getLendSource()));
        lendApply.setChannel(lendApplyBo.getChannel());
        lendApply.setAccountType(account.getAccountType());
        lendApply.setOrderNo(lendApplyBo.getStageOrderNo());
        lendApply.setCustomerIrr(FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getAnnualFeeRate()));
        lendApply.setLendFeeRate(FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getActualAnnualFeeRate()));
        lendApply.setFeeRate(null);
        lendApply.setCusOrderNo(lendApplyBo.getCusOrderNo());
        lendApply.setCutLineMode(lendApplyBo.getCutLineMode());

        bizFlowBizPojoGetter.coupon(input, lendApplyBo).ifPresent(coupon -> {
            lendApply.setCouponId(coupon.getCouponId());
            lendApply.setCouponType(coupon.getCouponType().name());
        });
        return lendApply;
    }


    protected ProcessResult doPersistence(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context, Runnable runnable) {
        try {
            runnable.run();
        } catch (DuplicateKeyException e) {
            String errorMsg = String.format(ErrorRspCode.DATABASE_DUPLICATE_KEY_EXCEPTION.getMsg(), ILendApplyService.TABLE_NAME);
            LELog.warn(log, e, () -> LogPayLoad.of(errorMsg, context.getInput().getBizSerial()));
            BizFlowResponseUtils.assembleSceneForBlock(context, MonitorAdaptorUtils.createBlockScenePayloadWithSeqNo(
                    ErrorRspCode.DATABASE_DUPLICATE_KEY_EXCEPTION.getCode(), errorMsg, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR));
            BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.ORDER_PERSISTENCE_SUCCESS);
            context.getLendApplyBo().updateLendResultReason(errorMsg);
            throw e;
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of(ErrorRspCode.DATABASE_PERSISTENCE_ERROR.getMsg(), context.getInput().getBizSerial()));
            BizFlowResponseUtils.assembleSceneForBlock(context, MonitorAdaptorUtils.createBlockScenePayload(ErrorRspCode.DATABASE_PERSISTENCE_ERROR));
            context.getLendApplyBo().updateLendResultReason(ErrorRspCode.DATABASE_PERSISTENCE_ERROR.getMsg());
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.ORDER_PERSISTENCE_SUCCESS, Boolean.FALSE);
            return createSuccessProcessResult();
        }
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.ORDER_PERSISTENCE_SUCCESS, Boolean.TRUE);
        return createSuccessProcessResult();
    }
}
