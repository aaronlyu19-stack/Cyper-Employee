package cn.caijiajia.repayengine.service.deduct.util;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.service.deduct.dto.RepaymentBillSeqStorage;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/12/14
 */
public class DeductBillDeductibleSelectorTest {

    /**
     * todolml 补充单元测试
     */
    @Test
    public void calcDeductBillSeqStorageDeductible() {
        DeductBillDeductibleSelector.calcDeductBillSeqStorageDeductible(Lists.newArrayList());
        DeductBillDeductibleSelector.splitByRepaymentBillNo("3333333333_2");
        DeductBillDeductibleSelector.splitByRepaymentBillNo("3333333333");

        DeductBillDeductibleSelector.findDeductBillDeductible(Maps.newHashMap());
        HashMap<String, List<RepaymentBillSeqStorage>> repaymentBillSeqStorageMap = Maps.newHashMap();
        repaymentBillSeqStorageMap.put("repaymentBillno",Lists.newArrayList());
        DeductBillDeductibleSelector.findDeductBillDeductible(repaymentBillSeqStorageMap);


        DeductBillDeductibleSelector.findDeductBillDeductible(Lists.newArrayList());
        DeductBillDeductibleSelector.findDeductBillDeductible(Lists.newArrayList(RepaymentBillSeqStorage.builder().seq(1).repaymentBillNo("13").build()));


        DeductBillDeductibleSelector.findDeductBillDeductible(RepaymentBillSeqStorage.builder()
                .deductBillSeqStorageList(Lists.newArrayList(RepaymentBillSeqStorage.DeductBillSeqStorage.builder()
                        .seq(1).deductBillNo("13").deductStatus(DeductStatus.DEDUCT_SUCCESS).build())).build());


        DeductBillDeductibleSelector.findDeductBillDeductible(RepaymentBillSeqStorage.builder()
                .deductBillSeqStorageList(Lists.newArrayList(RepaymentBillSeqStorage.DeductBillSeqStorage.builder()
                        .seq(1).deductBillNo("13").deductStatus(DeductStatus.DEDUCT_FAILED).build())).build());


        DeductBillDeductibleSelector.groupByBaseRepaymentBillNo(Lists.newArrayList());

        DeductBillDeductibleSelector.buildRepaymentBillSeqStorageList(Lists.newArrayList(DeductBill.builder().repaymentBillNo("213").build()));


        DeductBillDeductibleSelector.buildDeductBillSeqStorage(DeductBill.builder().build());



    }
}
