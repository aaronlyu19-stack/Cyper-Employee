package cn.caijiajia.repayengineapi.service.deduct;

import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductQueryResult;

/**
 * 扣款
 *
 * @author: wuqingwu
 * @create: 2025/05/27 17:48
 */
public interface IDeductPerformer {



    /**
     * 进行还款操作
     */
    DeductQueryResult doRepay(DeductBill deductBill);

    /**
     * 查询还款结果
     */
    DeductQueryResult doQuery(DeductBill deductBill);
}
