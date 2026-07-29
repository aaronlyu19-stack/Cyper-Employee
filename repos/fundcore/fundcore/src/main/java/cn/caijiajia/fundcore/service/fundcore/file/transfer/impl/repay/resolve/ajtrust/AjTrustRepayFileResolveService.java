package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.ajtrust;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2022-09-07.
 */
@Service
@SupportBank(value = BankEnum.AJTRUST)
public class AjTrustRepayFileResolveService implements IRepayFileResolveService {

    @Autowired
    private StagePlanMapper stagePlanMapper;

    /**
     * 根据执行日期查询还款计划
     *
     * @param execDt
     * @return
     */
    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        return getPlanByHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate());
    }

    public List<StagePlan> getPlanByHbRepaidTimeBetween(Date beginDate, Date endDate) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundRepaidTimeBetween(beginDate,
                        endDate).andFundEqualTo(BankEnum.AJTRUST.name()).andIsMarginIsNull();
        return stagePlanMapper.selectByExample(stagePlanExample);
    }
}
