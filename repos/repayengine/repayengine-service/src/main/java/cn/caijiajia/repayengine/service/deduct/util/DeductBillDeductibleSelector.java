package cn.caijiajia.repayengine.service.deduct.util;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.service.deduct.dto.RepaymentBillSeqStorage;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/12/14
 */
public class DeductBillDeductibleSelector {

    private DeductBillDeductibleSelector() {
    }

    /**
     * 根据DeductBill列表，决策出接下来需要处理的DeductBill
     */
    public static RepaymentBillSeqStorage.DeductBillSeqStorage calcDeductBillSeqStorageDeductible(List<DeductBill> deductBillList) {
        //如果存在兜底扣款单，需要踢出原扣款单。取出原扣款单号
        List<String> originDeductBillNoList = deductBillList.stream().filter(deductBill -> BooleanUtils.isTrue(deductBill.fetchExtInfo().getPaymentDeductFlag()))
                .map(DeductBill::getExtInfo).filter(item -> StringUtils.isNotBlank(item.getOriginDeductBillNo()))
                .map(DeductBillExtInfo::getOriginDeductBillNo).distinct()
                .collect(Collectors.toList());

        if(CollectionUtils.isNotEmpty(originDeductBillNoList)){
            //从列表中踢出原扣款单
            deductBillList.removeIf(item -> originDeductBillNoList.contains(item.getDeductBillNo()));
        }
        List<RepaymentBillSeqStorage> storage = buildRepaymentBillSeqStorageList(deductBillList);
        Map<String, List<RepaymentBillSeqStorage>> repaymentBillSeqStorageMap = groupByBaseRepaymentBillNo(storage);
        return findDeductBillDeductible(repaymentBillSeqStorageMap);
    }

    public static RepaymentBillSeqStorage splitByRepaymentBillNo(String repaymentBillNo) {
        String[] splitArr = StringUtils.split(repaymentBillNo, '_');
        if (splitArr.length <= 1) {
            return RepaymentBillSeqStorage.builder()
                    .baseRepaymentBillNo(repaymentBillNo)
                    .repaymentBillNo(repaymentBillNo)
                    .seq(0)
                    .build();
        }
        if (splitArr.length > 2) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_NO_ILLEGAL, repaymentBillNo);
        }

        return RepaymentBillSeqStorage.builder()
                .baseRepaymentBillNo(splitArr[0])
                .repaymentBillNo(repaymentBillNo)
                .seq(Integer.parseInt(splitArr[1]))
                .build();
    }

    /**
     * 根据RepaymentBill顺序相关存储器，决策出接下来需要处理的DeductBill
     * 若返回null，则没有需要处理的DeductBill
     */
    public static RepaymentBillSeqStorage.DeductBillSeqStorage findDeductBillDeductible(Map<String, List<RepaymentBillSeqStorage>> repaymentBillSeqStorageMap) {
        for (List<RepaymentBillSeqStorage> value : repaymentBillSeqStorageMap.values()) {
            RepaymentBillSeqStorage.DeductBillSeqStorage storage = findDeductBillDeductible(value);
            if (storage != null) {
                if (storage.getDeductStatus() == DeductStatus.INIT || storage.getDeductStatus() == DeductStatus.PRE_DEDUCT) {
                    return storage;
                }
            }
        }
        return null;
    }

    public static RepaymentBillSeqStorage.DeductBillSeqStorage findDeductBillDeductible(List<RepaymentBillSeqStorage> repaymentBillSeqStorages) {
        repaymentBillSeqStorages.sort(Comparator.comparingInt(RepaymentBillSeqStorage::getSeq).thenComparing(RepaymentBillSeqStorage::getRepaymentBillNo));
        for (RepaymentBillSeqStorage repaymentBillSeqStorage : repaymentBillSeqStorages) {
            RepaymentBillSeqStorage.DeductBillSeqStorage storage = findDeductBillDeductible(repaymentBillSeqStorage);
            if (storage != null) {
                return storage;
            }
        }
        return null;
    }

    public static RepaymentBillSeqStorage.DeductBillSeqStorage findDeductBillDeductible(RepaymentBillSeqStorage repaymentBillSeqStorage) {
        List<RepaymentBillSeqStorage.DeductBillSeqStorage> storageList = repaymentBillSeqStorage.getDeductBillSeqStorageList();
        storageList.sort(Comparator.comparingInt(RepaymentBillSeqStorage.DeductBillSeqStorage::getSeq).thenComparing(RepaymentBillSeqStorage.DeductBillSeqStorage::getDeductBillNo));
        for (RepaymentBillSeqStorage.DeductBillSeqStorage storage : storageList) {
            if (storage.getDeductStatus() == DeductStatus.DEDUCT_SUCCESS || storage.getDeductStatus() == DeductStatus.ABORTED) {
                continue;
            }
            return storage;
        }
        return null;
    }

    public static Map<String, List<RepaymentBillSeqStorage>> groupByBaseRepaymentBillNo(List<RepaymentBillSeqStorage> storage) {
        return storage.stream().collect(Collectors.groupingBy(RepaymentBillSeqStorage::getBaseRepaymentBillNo, Collectors.toList()));
    }

    /**
     * 根据DeductBill构建RepaymentBill顺序存储器
     */
    public static List<RepaymentBillSeqStorage> buildRepaymentBillSeqStorageList(List<DeductBill> deductBillList) {
        Map<String, RepaymentBillSeqStorage> repaymentBillSeqStorageByRepaymentBillNoMap = Maps.newHashMap();
        for (DeductBill deductBill : deductBillList) {
            String repaymentBillNo = deductBill.getRepaymentBillNo();
            RepaymentBillSeqStorage storage = repaymentBillSeqStorageByRepaymentBillNoMap.computeIfAbsent(repaymentBillNo, keyRepaymentBillNo -> splitByRepaymentBillNo(repaymentBillNo));
            storage.fetchDeductBillSeqStorageList().add(buildDeductBillSeqStorage(deductBill));
        }
        return Lists.newArrayList(repaymentBillSeqStorageByRepaymentBillNoMap.values());
    }

    public static RepaymentBillSeqStorage.DeductBillSeqStorage buildDeductBillSeqStorage(DeductBill deductBill) {
        return RepaymentBillSeqStorage.DeductBillSeqStorage.builder()
                .deductBillNo(deductBill.getDeductBillNo())
                .seq(deductBill.getDeductSeqNo())
                .deductStatus(deductBill.getDeductStatus())
                .build();
    }
}
