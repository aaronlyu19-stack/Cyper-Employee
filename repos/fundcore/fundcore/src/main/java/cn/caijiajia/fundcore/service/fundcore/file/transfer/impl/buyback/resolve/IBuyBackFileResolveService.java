package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.buyback.resolve;

import cn.caijiajia.fundcore.domain.StagePlan;

import java.util.Date;
import java.util.List;

/**
 *
 *
 * @Author admin
 * @Date 2022-05-13 09:16
 * @Version 1.0
 **/
public interface IBuyBackFileResolveService {

    /**
     * 根据执行日期查询回购还款计划
     *
     * @param bank
     * @param execDt
     * @return
     */
    List<String> getBuyBackPlans(String bank, Date execDt);
}
