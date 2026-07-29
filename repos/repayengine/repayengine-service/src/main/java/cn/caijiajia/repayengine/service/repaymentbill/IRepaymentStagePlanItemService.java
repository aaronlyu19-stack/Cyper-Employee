package cn.caijiajia.repayengine.service.repaymentbill;

import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/03/29 10:17
 */
public interface IRepaymentStagePlanItemService {

    List<RepaymentStagePlanItem> getByOrderNoAndRepaymentBillNo(List<String> repaymentBillNoList,String orderNo);
}
