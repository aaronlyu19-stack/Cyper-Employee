package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.margin.resolve;

import cn.caijiajia.fundcore.domain.StagePlan;

import java.util.Date;
import java.util.List;

/**
 *
 *
 * @Author wuhw
 * @Date 2022-05-13 09:16
 * @Version 1.0
 **/
public interface IMarginFileResolveService {

    /**
     * 根据执行日期查询代偿还款计划
     *
     * @param bank
     * @param execDt
     * @return
     */
    List<StagePlan> getMarginPlans(String bank, Date execDt);
}
