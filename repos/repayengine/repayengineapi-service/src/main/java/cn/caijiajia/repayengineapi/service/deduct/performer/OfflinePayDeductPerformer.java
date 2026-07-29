package cn.caijiajia.repayengineapi.service.deduct.performer;

import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductQueryResult;
import cn.caijiajia.repayengineapi.service.deduct.IDeductPerformer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 线下支付扣款实现
 *
 * @author: wuqingwu
 * @create: 2025/05/28 14:10
 */

@Slf4j
@Service
public class OfflinePayDeductPerformer implements IDeductPerformer {
    @Override
    public DeductQueryResult doRepay(DeductBill deductBill) {
        return DeductQueryResult.builder().deductResult(DeductQueryResult.DeductResult.UNKNOWN).build();
    }

    @Override
    public DeductQueryResult doQuery(DeductBill deductBill) {
        return DeductQueryResult.builder().deductResult(DeductQueryResult.DeductResult.SUCCESS).build();
    }
}
