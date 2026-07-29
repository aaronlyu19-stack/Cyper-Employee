package cn.caijiajia.repayengine.service.income.repository;

import cn.caijiajia.repayengine.service.income.repository.dto.IncomeBill;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/7
 */
public interface IIncomeBillRepository {

    /**
     * 批量插入
     */
    void insertBatch(List<IncomeBill> incomeBillList);
}
