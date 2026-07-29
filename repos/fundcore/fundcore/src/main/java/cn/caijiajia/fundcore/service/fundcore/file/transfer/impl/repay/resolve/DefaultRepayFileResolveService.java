package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve;

import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 默认实现类
 *
 * @Author wangjingyuan
 * @Date 2019-08-28 14:17
 * @Version 1.0
 **/
@Slf4j
@Service
public class DefaultRepayFileResolveService implements IRepayFileResolveService {

    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 根据执行日期查询还款计划
     *
     * @param execDt
     * @return
     */
    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        return stagePlanService.getPlanByHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate());
    }
}
