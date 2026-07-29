package cn.caijiajia.repayengine.service.deduct.dto;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * RepaymentBill顺序相关存储器
 *
 * @author liMingLiang
 * @date 2020/12/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentBillSeqStorage {

    private String repaymentBillNo;

    private int seq;

    private String baseRepaymentBillNo;

    private List<DeductBillSeqStorage> deductBillSeqStorageList;

    public List<DeductBillSeqStorage> fetchDeductBillSeqStorageList() {
        if (deductBillSeqStorageList == null) {
            deductBillSeqStorageList = Lists.newArrayList();
        }
        return deductBillSeqStorageList;
    }

    /**
     * DeductBill顺序相关存储器
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeductBillSeqStorage {

        private String deductBillNo;

        private int seq;

        private DeductStatus deductStatus;

    }
}
