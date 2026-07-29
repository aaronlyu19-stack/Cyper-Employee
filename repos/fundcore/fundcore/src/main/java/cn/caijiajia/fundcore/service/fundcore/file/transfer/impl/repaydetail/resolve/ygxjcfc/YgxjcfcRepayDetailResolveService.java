package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.ygxjcfc;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 阳光消金代偿后还款文件推送，在代偿文件推送后两小时再推送，依赖代偿文件的打标
 * <p>
 * Created by huangshimin on 2021-06-03.
 */
@Service
@SupportBank(value = BankEnum.YGXJCFC, supportBanks = {BankEnum.SNBANK})
public class YgxjcfcRepayDetailResolveService implements IRepayDetailResolveService {

    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Override
    public List<String> getStagePlans(Date execDt) {
        List<StagePlan> stagePlans = queryStagePlans(execDt);
        return stagePlans.stream().map(plan -> new StringBuilder(plan.getStageOrderNo()).append("#").append(plan.getStageNo()).toString())
                .collect(toList());
    }

    private List<StagePlan> queryStagePlans(Date execDt) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andIsMarginEqualTo(true).andHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanMapper.selectByExample(stagePlanExample);
    }
}
