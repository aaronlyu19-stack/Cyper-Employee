package cn.caijiajia.lendengine.lendapply.repository;

import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * @author limingliang
 */
@Repository
public class FacadeLendApplyRepository {

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private ILendRecordService lendRecordService;

    /**
     * 根据bizSerial查询借款申请
     */
    public LendApply getLendApply(String bizSerial, boolean fetchExtField) {
        return lendApplyService.getByBizSerial(bizSerial, fetchExtField);
    }

    /**
     * 根据stageOrderNo查询借款申请
     */
    public LendApply getLendApplyByStageOrderNo(String stageOrderNo, boolean fetchExtField) {
        return lendApplyService.getByOrderNo(stageOrderNo, fetchExtField);
    }

    public void updateLendApply(String bizSerial, LendApplyStatus status, String statusDesc) {
        statusDesc = TradeUtils.nvl(statusDesc, status.getCaption());
        lendApplyService.updateStatusBySerial(bizSerial, status, StringUtils.left(statusDesc, 62), LEConstants.SYSTEM);
    }

    public void updateLendRecord(String bizSerial, LendStatus lendStatus, String statusDesc) {
        updateLendRecord(bizSerial, lendStatus, statusDesc, null);
    }

    public void updateLendRecord(String bizSerial, LendStatus lendStatus, String statusDesc, String snapshot) {
        statusDesc = TradeUtils.nvl(statusDesc, lendStatus.getCaption());
        LendRecord lendRecord = new LendRecord();
        lendRecord.setBizSerial(bizSerial);
        lendRecord.setLendStatus(lendStatus);
        lendRecord.setStatusDesc(StringUtils.left(statusDesc, 62));
        lendRecord.setLendSnapshot(snapshot);
        lendRecordService.update(lendRecord);
    }

    public void updateLendRecord(String bizSerial, String snapshot) {
        LendRecord lendRecord = new LendRecord();
        lendRecord.setBizSerial(bizSerial);
        lendRecord.setLendSnapshot(snapshot);
        lendRecordService.updateSnapShot(bizSerial, snapshot);
    }


}
