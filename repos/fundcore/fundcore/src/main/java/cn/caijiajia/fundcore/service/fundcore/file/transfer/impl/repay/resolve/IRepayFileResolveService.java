package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve;

import cn.caijiajia.fundcore.domain.StagePlan;

import java.util.Date;
import java.util.List;

/**
 *
 *
 * @Author wangjingyuan
 * @Date 2019-08-28 14:16
 * @Version 1.0
 **/
public interface IRepayFileResolveService {

    /**
     * 根据执行日期查询还款计划
     *
     * @param execDt
     * @return
     */
    List<StagePlan> getRepayPlans(Date execDt);

    /**
     * 根据执行日期查询提前结清
     * @param execDt
     * @return
     */
    default List<StagePlan> getEarlyRepayPlans(Date execDt) {
        return null;
    }
}
