package cn.caijiajia.repayengine.service.repaymentbill.dto;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.service.deduct.dto.RepaymentBillSeqStorage;
import lombok.*;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * @description: 还款单顺序相关对象
 * @author: wuqingwu
 * @create: 2024/04/08 17:56
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentBillSeqBo {

    private String repaymentBillNo;

    private int seq;

    private String repaymentBillBaseNo;


    private List<DeductBillSeqBo> deductBillSeqBoList;

    public List<DeductBillSeqBo> fetchDeductBillSeqBoList() {
        if (deductBillSeqBoList == null) {
            deductBillSeqBoList = Lists.newArrayList();
        }
        return deductBillSeqBoList;
    }

    /**
     * DeductBill顺序相关存储器
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeductBillSeqBo {

        private String deductBillNo;

        private DeductStatus deductStatus;

    }
}
