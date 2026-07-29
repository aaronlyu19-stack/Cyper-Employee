package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.claim;

import cn.caijiajia.fundcore.domain.StagePlan;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2022-07-04.
 */
public interface IClaimFileResolveService {

    /**
     * 根据执行日期查询代偿还款计划
     *
     * @param bank
     * @param execDt
     * @return
     */
    List<String> getClaimFilePlan(String bank, Date execDt);
}
