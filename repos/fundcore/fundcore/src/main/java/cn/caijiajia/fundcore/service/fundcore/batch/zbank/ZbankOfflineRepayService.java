package cn.caijiajia.fundcore.service.fundcore.batch.zbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.zbank.ZbankRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @author 胡彪
 * @date 2019-09-23
 */
@Slf4j
@Service
public class ZbankOfflineRepayService extends LimitQueryService {

    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    private ZbankRepaySuccessService zbankRepaySuccessService;


    @Override
    public Integer getCount(Date date) {
        return stagePlanMapper.countByExample(createStagePlanExample(date));
    }

    public void execute(Date date) {
        execute0(date);
    }

    protected void newPipelineTask(StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setBank(BankEnum.ZBANK);
        repaySuccessInfo.setOrderNo(stagePlan.getStageOrderNo());
        repaySuccessInfo.setUid(stageOrder.getUid());
        repaySuccessInfo.setStageList(Collections.singletonList(stagePlan.getStageNo()));
        zbankRepaySuccessService.doAfterStagePlanPayOff(repaySuccessInfo);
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
        Date realDate = new DateTime(date).plusDays(1).toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andRepayDateEqualTo(realDate).andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andHbRepaidTimeLessThan(realDate).andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }
}
