package cn.caijiajia.lendengine.lendapply.repository;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.extend.IExtendService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.lendengine.util.CutLineModeEnumUtil;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
@Slf4j
@Repository
public class FacadeLendApplySpecialRepository {

    private static final int MAX_QUERY_LEND_RECORD_COUNT = 8;

    @Autowired
    private FacadeLendApplyRepository facadeLendApplyRepository;

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private ILendRecordService lendRecordService;

    @Autowired
    private IExtendService iExtendService;

    public void updateLendApplyAfterCreateOrder(LendApply lendApply) {
        lendApplyService.updateApplyByApplyNo(lendApply.getLendApplyNo(), lendApply.getApplyStatus(), lendApply.getOrderNo(), lendApply.getStatusDesc());
    }

    /**
     * 更新借款信息，使用权益时更新
     * @param lendApply     借款订单信息
     */
    public void updateLendApplyUseEquity(LendApply lendApply) {
        int i = lendApplyService.updateByApplyNo(lendApply);
        if (i != 1) {
            LELog.warn(log, null, () -> LogPayLoad.of("更新lendApply权益失败，数据不存在或状态不为init、confirmed", lendApply));
            throw ExceptionUtils.newClientException(ErrorRspCode.ORDER_CAN_NOT_UPDATE);
        }
    }

    public void updateLendApplyExtension(String extNo, Map<String, Object> extFieldMap) {
        iExtendService.update(extNo, JSON.toJSONString(extFieldMap));
    }

    public void updateLendApplyExtensionBySerial(String bizSerial, Map<String, Object> extField) {
        LendApply lendApply = facadeLendApplyRepository.getLendApply(bizSerial, false);
        iExtendService.update(lendApply.getExtNo(), JSON.toJSONString(extField));
    }

    public void saveLendApply(LendApply lendApply) {
        lendApplyService.saveNewV2(lendApply, LEConstants.SYSTEM);
    }

    /**
     * 风控审核后数据更新
     */
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void saveLendDataAfterLoanAudit(LendApplyCommitInput input, LendRecord lendRecord, String msg) {
        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.auditing, msg);
        try {
            lendRecordService.saveNoLock(lendRecord);
        } catch (DuplicateKeyException e) {
            LELog.warn(log, e, () -> LogPayLoad.of("持久化lendRecord发生重复key异常，已忽略并继续流程", lendRecord));
        }
    }

    /**
     * 风控审核后数据更新
     */
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void saveEquityCallHold(LendApplyCommitInput input) {
        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.equityHold, LendApplyStatus.equityHold.getCaption());
    }

    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void updateLendDataForAuditPass(LendApplyCommitInput input, LendApplyBo.LendRecordDataBo lendRecordData, String lendResultReason) {
        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.audited, lendResultReason);
//        facadeLendApplyRepository.updateLendRecord(lendRecordData.getBizSerial(), LendStatus.audited, lendResultReason);
    }

    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void updateLendDataForAuditPassCutLine(LendApplyCommitInput input, LendApplyBo lendApplyBo, String lendResultReason) {
        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.audited, lendResultReason);
        if (CutLineModeEnumUtil.isCutLineMode(lendApplyBo.getCutLineMode())) {
            facadeLendApplyRepository.updateLendRecord(lendApplyBo.fetchCutLineInfo().getCutLineLendBizSerial(), LendStatus.lendFailed, LendStatus.lendFailed.getCaption(), LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
        }
    }

    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void updateLendDataForAuditing(LendApplyCommitInput input, LendApplyBo.LendRecordDataBo lendRecordData, String lendResultReason) {
        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.auditing, lendResultReason);
//        facadeLendApplyRepository.updateLendRecord(lendRecordData.getBizSerial(), LendStatus.audited, lendResultReason);
    }

    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void updateLendDataForLendingSubmit(LendApplyCommitInput input, LendApplyBo.LendRecordDataBo lendRecordData, String lendResultReason) {
        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.lending, lendResultReason);
        facadeLendApplyRepository.updateLendRecord(lendRecordData.getBizSerial(), LendStatus.lending, lendResultReason);
    }

    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void updateLendDataForCrediting(LendApplyCommitInput input, LendApplyBo lendApplyBo, String lendResultReason, boolean ignore, ProcessContext<LendApplyCommitContext> processContext) {
        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.crediting, lendResultReason);

        // 是否来自轻资产预借款轮询流程
        boolean isLightPreLoanProcess = BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.PRE_LIGHT_LOAN).orElse(false);
        // 轻资产预借款授信流程，此时还没初始化lendRecord
        if (isLightPreLoanProcess) {
            return;
        }
        if (!ignore) {
            facadeLendApplyRepository.updateLendRecord(lendApplyBo.getLendRecordDataBo().getBizSerial(), LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
        }
    }

    /**
     * 资方路由后切换资方
     */
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void switchAfterRouteBank(String lendApplyBizSerial, LendApplyBo lendApplyBoOld, LendApplyBo lendApplyBoNew, LendRecord lendRecordNew) {
        LendApply lendApply = facadeLendApplyRepository.getLendApply(lendApplyBizSerial, false);
        LendApplyBo.LendRecordDataBo beforeLendRecordDataBo = lendApplyBoOld.fetchLendRecordDataBo();
        // 把之前的改为失败
        facadeLendApplyRepository.updateLendRecord(beforeLendRecordDataBo.getBizSerial(), LendStatus.lendFailed, lendApplyBoNew.getLendResultReason(), LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBoOld));
        updateLendApplyExtension(lendApply.getExtNo(), lendApplyBoNew.getExtField());
        updateLendApplyBank(lendApplyBizSerial, lendApplyBoNew);
        try {
            lendRecordService.saveNoLock(lendRecordNew);
        } catch (DuplicateKeyException e) {
            LELog.warn(log, e, () -> LogPayLoad.of("持久化lendRecord发生重复key异常，已忽略并继续流程", lendRecordNew));
        }
    }


    /**
     * 直接更新资方
     */
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void updateBankDirectly(String lendApplyBizSerial, LendApplyBo lendApplyBo) {
        updateLendApplyBank(lendApplyBizSerial, lendApplyBo);
        updateLendRecordBank(lendApplyBo);
    }

    /**
     * 更新年化费率
     */
    public void updateFeeRate(String stageOrderNo, BigDecimal lendFeeRate, BigDecimal customerIrr, BigDecimal feeRate) {
        lendApplyService.updateFeeRate(stageOrderNo, lendFeeRate, customerIrr, feeRate);
    }

    public void updateLendApplyBank(String lendApplyBizSerial, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        lendApplyService.switchAssetV2(lendApplyBizSerial, lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId(), LEConstants.SYSTEM);
    }

    private void updateLendRecordBank(LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        String snapshot = LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo);
        lendRecordService.updateBankV2(lendRecordDataBo.getBizSerial(), lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId(), lendApplyBo.getFundLendMode(), snapshot);
    }


    public List<LendRecord> fetchLendRecordFailedAfterSwitchBank(LendApplyBo lendApplyBo, boolean fetchSnapShot) {
        List<LendRecord> lendRecordList = lendRecordService.getListByOrderNo(lendApplyBo.getStageOrderNo(), fetchSnapShot);
        int initCount = CollectionUtils.size(lendRecordList);

        if (initCount > MAX_QUERY_LEND_RECORD_COUNT && fetchSnapShot) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.QUERY_RECORD_COUNT_TOO_MUCH.getMsg(),
                    "LendRecord", initCount + "条"));
        }
        if (initCount < 2) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.QUERY_RECORD_COUNT_NOT_MATCH.getMsg(),
                    "LendRecord", "初始-" + initCount + "条"));
            throw ExceptionUtils.newClientException(ErrorRspCode.QUERY_RECORD_COUNT_NOT_MATCH, "初始" + initCount + "条");
        }
        lendRecordList = lendRecordList.stream()
                .filter(lendRecord -> lendRecord.getLendStatus() == LendStatus.lendFailed)
                .sorted(Comparator.comparingInt(LendRecord::getId))
                .collect(Collectors.toList());
        int filteredCount = CollectionUtils.size(lendRecordList);
        if (initCount - filteredCount > 1) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.QUERY_RECORD_COUNT_NOT_MATCH.getMsg(),
                    "LendRecord", initCount, filteredCount));
            throw ExceptionUtils.newClientException(ErrorRspCode.QUERY_RECORD_COUNT_NOT_MATCH, "差异" + (initCount - filteredCount) + "条");
        }
        return lendRecordList;
    }

    public List<LendRecord> fetchLendRecordFailedBeforeSwitchBank(String stageOrderNo) {
        List<LendRecord> lendRecordList = lendRecordService.getListByOrderNo(stageOrderNo, Boolean.TRUE);
        int initCount = CollectionUtils.size(lendRecordList);

        if (initCount > MAX_QUERY_LEND_RECORD_COUNT) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.QUERY_RECORD_COUNT_TOO_MUCH.getMsg(),
                    "LendRecord", initCount + "条"));
        }
        return lendRecordList;
    }

}
