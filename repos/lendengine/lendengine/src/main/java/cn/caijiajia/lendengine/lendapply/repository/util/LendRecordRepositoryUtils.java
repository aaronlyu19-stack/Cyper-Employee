package cn.caijiajia.lendengine.lendapply.repository.util;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.decision.BankInfoByLendRecord;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
public class LendRecordRepositoryUtils {

    private LendRecordRepositoryUtils() {
    }

    public static List<BankInfoByLendRecord> fetchBankInfoByLendRecordList(List<LendRecord> lendRecordList) {
        if (CollectionUtils.isEmpty(lendRecordList)) {
            return Lists.newArrayList();
        }
        return lendRecordList.stream().map(lendRecord -> {
            LendApplyBo lendApplyBo = LendApplyEntranceBuilder.restoreLendApplyBo(lendRecord.getLendSnapshot());
            return buildFromLendRecord(lendRecord, lendApplyBo);
        }).collect(Collectors.toList());
    }


    private static BankInfoByLendRecord buildFromLendRecord(LendRecord lendRecord, LendApplyBo lendApplyBo) {
        BankInfoByLendRecord bankInfoByLendRecord = new BankInfoByLendRecord();
        bankInfoByLendRecord.setBank(lendRecord.getAssetBank());
        bankInfoByLendRecord.setAssetId(lendRecord.getAssetProductId());
        bankInfoByLendRecord.setBizSerial(lendRecord.getBizSerial());
        bankInfoByLendRecord.setDockingResultReason(StringUtils.trimToEmpty(lendApplyBo.fetchLendRecordDataBo().fetchDockingResult().getRawReason()));
        return bankInfoByLendRecord;
    }
}
