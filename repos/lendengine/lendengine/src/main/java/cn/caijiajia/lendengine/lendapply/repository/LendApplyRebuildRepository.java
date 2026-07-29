package cn.caijiajia.lendengine.lendapply.repository;

import cn.caijiajia.lendengine.common.constant.LEConstants;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author handian
 * @Date 2021/11/18 15:45
 * @Description:
 */
@Slf4j
@Repository
public class LendApplyRebuildRepository {

    @Autowired
    private FacadeLendApplyRepository facadeLendApplyRepository;


    @Autowired
    private ILendRecordService lendRecordService;

    @Autowired
    private ILendApplyService lendApplyService;


    /**
     * 根据parentBizSerial查找最新apply记录
     *
     * @param parentBizSerial
     * @return
     */
    public LendApply queryLendApplyByParentBizSerial(String parentBizSerial) {
        return lendApplyService.getByBizSerialCompatible(parentBizSerial, true);
    }

    /**
     * 根据orderNo查找最新record记录
     *
     * @param lendRecordBizSerial
     * @return
     */
    public LendRecord queryRecordByOrderNo(String lendRecordBizSerial) {
        return lendRecordService.getByBizSerial(lendRecordBizSerial, true);
    }


    /**
     * 更新原纪录至终态，新增记录
     *
     * @param oldLendApply
     * @param oldLendRecord
     * @param failedReason
     * @param newLendApply
     */
    @Transactional(rollbackFor = Exception.class, value = "lendengineTransactionManager")
    public void makeOldFailureAndSaveNew(LendApply oldLendApply, LendRecord oldLendRecord, String failedReason, LendApply newLendApply) {
        facadeLendApplyRepository.updateLendApply(oldLendApply.getBizSerial(), oldLendApply.getApplyStatus(), failedReason);
        if (oldLendRecord != null) {
            facadeLendApplyRepository.updateLendRecord(oldLendRecord.getBizSerial(), oldLendRecord.getLendStatus(), failedReason, oldLendRecord.getLendSnapshot());
        }
        lendApplyService.saveNewV2(newLendApply, LEConstants.SYSTEM);
    }

    @Transactional(rollbackFor = Exception.class, value = "lendengineTransactionManager")
    public void save(LendApply lendApply, LendRecord lendRecord) {
        lendApplyService.saveNewV2(lendApply, LEConstants.SYSTEM);
        lendRecordService.saveNoLock(lendRecord);
    }


}
