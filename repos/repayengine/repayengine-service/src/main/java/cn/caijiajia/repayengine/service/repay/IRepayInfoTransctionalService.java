package cn.caijiajia.repayengine.service.repay;

import cn.caijiajia.repayengine.domain.context.RepayApplyContext;

/**
 * @description: 还款保存事务控制
 * @author: wuqingwu
 * @create: 2021/07/30 18:54
 */
public interface IRepayInfoTransctionalService {
    void batchUpdateRepayApplyAndBills(RepayApplyContext repayContext);
}
