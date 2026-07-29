package cn.caijiajia.fundcore.service.fundcore.batch.srcb;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.srcb.SrcbRepaySuccessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class SrcbSysRepayService extends LimitQueryService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private SrcbRepaySuccessService srcbRepaySuccessService;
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
                .andRepayDateEqualTo(date)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andHbPreStatusEqualTo(RepayCheckEnum.REPAY_ADVANCE.name())
                .andHbRepaidTimeLessThan(date)
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    private void newPipelineTask(StagePlan stagePlan) {
        srcbRepaySuccessService.newPipelineTask(stagePlan);
    }
}
