package cn.caijiajia.repayengine.service.repaymentbill;

import cn.caijiajia.repayengine.common.enums.IncomeBillStatusEnum;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/04/10 10:33
 */
public interface IRepaymentIncomeBillService {

    /**
     * 批量保存入账单
     * @param repaymentIncomeBillList
     */
    void batchSaveIncomeBill(List<RepaymentIncomeBill> repaymentIncomeBillList);

    /**
     * 根据入账单流水号获取指定入账单
     * @param incomeBillNo
     * @return
     */
    RepaymentIncomeBill getByIncomeBillNo(String incomeBillNo);

    /**
     * 根据还款单流水号获取入账单列表
     * @param repaymentBillNo
     * @return
     */
    List<RepaymentIncomeBill> getByRepaymentBillNo(String repaymentBillNo, IncomeBillStatusEnum incomeBillStatusEnum);


    /**
     * 根据入账单流水号更新数据
     * @param incomeBillNo
     * @param repaymentIncomeBill
     */
    void updateByIncomeBillNo(String incomeBillNo,RepaymentIncomeBill repaymentIncomeBill);
}
