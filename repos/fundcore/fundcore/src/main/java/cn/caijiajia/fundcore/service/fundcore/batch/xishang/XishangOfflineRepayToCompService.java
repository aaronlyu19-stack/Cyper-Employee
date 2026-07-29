package cn.caijiajia.fundcore.service.fundcore.batch.xishang;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author machi
 */
@Slf4j
@Service
public class XishangOfflineRepayToCompService extends LimitQueryService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;
    @Autowired
    private ClearingRepayService clearingRepayService;

    @Override
    public Integer getCount(Date date) {
        List<StagePlan> stagePlans = getStagePlans(date);
        if (CollectionUtils.isNotEmpty(stagePlans)) {
            return stagePlans.size();
        }
        return 0;
    }

    /**
     * 将应分润更新为应代偿
     *
     * @param date
     * @param begin
     * @param limit
     */
    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<StagePlan> stagePlans = getStagePlans(date);
        if (CollectionUtils.isNotEmpty(stagePlans)) {
            stagePlans.stream().forEach(plan -> clearingRepayService.markDueLabel(BankEnum.XISHANG.name(),
                    plan.getStageOrderNo(), plan.getStageNo(), ClearingRepayLabelEnum.COMPENSATORY));
        }
    }

    private List<StagePlan> getStagePlans(Date date) {
        date = LocalDate.fromDateFields(date).minusDays(configs.getFundcoreRepayGracePeriod().get(DbKeyThreadlocalStore.getBankThreadLocal())).toDate();
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andRepayDateLessThan(date)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanService.getStagePlanByExample(example);
    }

    public void execute(Date date) {
        execute0(date);
    }

    @Override
    public Integer limit() {
        return 500;
    }
}
