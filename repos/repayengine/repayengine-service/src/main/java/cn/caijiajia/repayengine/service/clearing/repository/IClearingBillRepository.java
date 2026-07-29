package cn.caijiajia.repayengine.service.clearing.repository;

import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/5/7
 */
public interface IClearingBillRepository {

    /**
     * 批量插入
     */
    void insertBatch(List<ClearingBill> clearingBillList);

    List<ClearingBill> selectList(List<String> repaymentBillNoList);
}
