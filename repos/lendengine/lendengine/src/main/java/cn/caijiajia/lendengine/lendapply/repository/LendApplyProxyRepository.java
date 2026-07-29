package cn.caijiajia.lendengine.lendapply.repository;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyExtFieldConstants;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.lendengine.service.orderpayoff.IOrderPayOffService;
import cn.caijiajia.lendengine.service.orderpayoff.OrderPayOff;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 借款申请相关数据库操作门面，数据库的「增删改」操作由该服务代理
 *
 * @author limingliang
 */
@Repository
public class LendApplyProxyRepository {

    @Autowired
    private FacadeLendApplyRepository facadeLendApplyRepository;

    @Autowired
    private ILendRecordService lendRecordService;

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private Configs configs;

    @Autowired
    private IOrderPayOffService orderPayOffService;

    public LendRecord safetyFetchLendRecordByLendApply(String param, LendApply lendApply) {
        return fetchLendRecordByLendApply(lendApply)
                .orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.LEND_APPLY_NOT_FOUND, param));
    }

    public Optional<LendRecord> fetchLendRecordByLendApply(LendApply lendApply) {
        if (lendApply == null) {
            return Optional.empty();
        }
        String lendRecordBizSerial = MapUtils.getString(lendApply.getExtField(), LendApplyExtFieldConstants.KEY_LEND_RECORD_BIZ_SERIAL);
        if (StringUtils.isBlank(lendRecordBizSerial)) {
            return Optional.empty();
        }
        return Optional.ofNullable(lendRecordService.getByBizSerial(lendRecordBizSerial, true));
    }

    /**
     * 交易记录置失败，终态
     */
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void makeFailure(LendApply lendApply, LendRecord lendRecord, String failedReason) {
        facadeLendApplyRepository.updateLendApply(lendApply.getBizSerial(), lendApply.getApplyStatus(), failedReason);

        if (lendRecord != null) {
            facadeLendApplyRepository.updateLendRecord(lendRecord.getBizSerial(), lendRecord.getLendStatus(), failedReason, lendRecord.getLendSnapshot());
        }
    }

    /**
     * 借款成功记录更新，终态
     */
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void lendSuccess(LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();

        facadeLendApplyRepository.updateLendApply(input.getBizSerial(), LendApplyStatus.lent, lendApplyBo.getLendResultReason());
        facadeLendApplyRepository.updateLendRecord(lendRecordData.getBizSerial(), LendStatus.lent, lendApplyBo.getLendResultReason(), LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
    }

    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void updateStatusForRepair(LendApply lendApply, LendRecord lendRecord) {
        if (LendApplyStatus.isPayOff(lendApply.getApplyStatus())) {
            OrderPayOff orderPayOff = new OrderPayOff();
            orderPayOff.setUid(lendApply.getUid());
            orderPayOff.setOrderNo(lendApply.getOrderNo());
            orderPayOff.setOrderStatus(LendApplyStatus.payoff);
            orderPayOffService.saveNoError(orderPayOff);
            lendApply.setApplyStatus(LendApplyStatus.lent);
        }
        lendApplyService.updateStatusNoLockByOrderNo(lendApply.getApplyStatus(), lendApply.getStatusDesc(), lendApply.getOrderNo());
        if (lendRecord != null) {
            lendRecordService.update(lendRecord);
        }
    }

    public void updateCutLineMode(LendApplyBo lendApplyBo) {
        lendApplyService.updateCutLineMode(lendApplyBo.getLendApplyNo(), lendApplyBo.getCutLineMode());
    }
}
