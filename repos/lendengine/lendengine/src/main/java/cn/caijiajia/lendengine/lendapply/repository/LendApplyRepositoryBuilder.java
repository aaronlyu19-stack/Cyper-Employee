package cn.caijiajia.lendengine.lendapply.repository;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;

/**
 * @author limingliang
 */
public class LendApplyRepositoryBuilder {

    private LendApplyRepositoryBuilder() {
    }

    public static LendRecord buildLendRecord(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid(input.getUid());
        lendRecord.setBizType(account.getBizType());
        lendRecord.setOrderNo(lendApplyBo.getStageOrderNo());
        lendRecord.setBizSerial(lendRecordDataBo.getBizSerial());
        lendRecord.setLendCardId(lendRecordDataBo.getLendCardId());
        lendRecord.setAssetProductId(lendRecordDataBo.getAssetId());
        lendRecord.setAssetBank(lendRecordDataBo.getBank());
        lendRecord.setLendStatus(LendStatus.init);
        lendRecord.setStatusDesc(LendStatus.init.getCaption());
        lendRecord.setLendSnapshot(LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
        lendRecord.setFundTag(lendApplyBo.getFundLendMode());
        lendRecord.setLendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        return lendRecord;
    }


    public static LendRecord buildLendRecordCutLine(LendApplyCommitInput input, LendApplyBo lendApplyBo, String assetBank, String assetId) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        LendRecord lendRecord = new LendRecord();
        lendRecord.setUid(input.getUid());
        lendRecord.setBizType(account.getBizType());
        lendRecord.setOrderNo(lendApplyBo.getStageOrderNo());
        lendRecord.setBizSerial(lendApplyBo.getCutLineInfo().getCutLineLendBizSerial());
        lendRecord.setLendCardId(lendRecordDataBo.getLendCardId());
        lendRecord.setAssetProductId(assetId);
        lendRecord.setAssetBank(assetBank);
        lendRecord.setLendStatus(LendStatus.lendFailed);
        lendRecord.setStatusDesc(LendStatus.lendFailed.getCaption());
        lendRecord.setLendSnapshot(LendApplyEntranceBuilder.buildSnapshotForLendRecord(lendApplyBo));
        return lendRecord;
    }

}
