package cn.caijiajia.repayengine.service.repaytrial.repository;

import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
public interface IRepayTrialBillRepository {

    /**
     * 批量插入
     */
    void insert(RepayTrialBill repayTrialBill);

    /**
     * 查询
     */
    List<RepayTrialBill> selectByRepayApplyNo(String repayApplyNo);

    List<RepayTrialBill> selectByRepayTrialBillNo(String repayTrialBillNo);
}
