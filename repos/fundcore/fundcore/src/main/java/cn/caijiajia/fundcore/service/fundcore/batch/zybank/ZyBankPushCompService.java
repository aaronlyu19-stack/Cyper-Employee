package cn.caijiajia.fundcore.service.fundcore.batch.zybank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.zybank.ZybankRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ZyBankPushCompService extends LimitQueryService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private ZybankRepaySuccessService zybankRepaySuccessService;
    @Autowired
    private ClearingRepayService clearingRepayService;
    @Override
    public Integer getCount(Date date) {
        return stagePlanMapper.countByExample(createStagePlanExample(date));
    }

    public void execute(Date date) {
        execute0(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        stagePlanExample.setOrderByClause("id limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlans.forEach(this::newPipelineTask);
    }

    @Override
    public Integer limit() {
        return 500;
    }

    private StagePlanExample createStagePlanExample(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateLessThanOrEqualTo(new DateTime(date).minusDays(configs.getFundcoreRepayGracePeriod().get(BankEnum.ZYBANK.name())).withTimeAtStartOfDay().toDate())
                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    private void newPipelineTask(StagePlan stagePlan) {
        if(stagePlan.getIsMargin()==null||!stagePlan.getIsMargin()){
            StagePlan stagePlanBo=new StagePlan();
            stagePlanBo.setId(stagePlan.getId());
            stagePlanBo.setIsMargin(true);
            stagePlanMapper.updateByPrimaryKeySelective(stagePlanBo);
            zybankRepaySuccessService.newPipelineTask(stagePlan,true);

            updateClearingRepay(stagePlan);
        }
    }

    private void updateClearingRepay(StagePlan stagePlan) {
        clearingRepayService.markPreActualLabel(stagePlan.getFund(), stagePlan.getStageOrderNo(), Arrays.asList(stagePlan.getStageNo()), ClearingRepayLabelEnum.COMPENSATORY);

    }
}
