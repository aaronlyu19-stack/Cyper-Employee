package cn.caijiajia.fundcore.service.fundcore.batch.haiercash;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.AbstractLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.haiercash.HaiercashIncomeNotifyService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2022-01-01.
 */
@Service
public class HaiercashPushRepayInfoService extends AbstractLimitQueryService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private HaiercashIncomeNotifyService haiercashIncomeNotifyService;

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

    public void newPipelineTask(StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        Map<String, String> ext = new HashMap<>();
        ext.put("online", String.valueOf(Boolean.FALSE));
        IncomeNotify incomeNotify = IncomeNotify.builder()
                .stageOrderNo(stageOrder.getStageOrderNo())
                .bank(stageOrder.getFund())
                .uid(stageOrder.getUid())
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder()
                        .stageNo(stagePlan.getStageNo())
                        .build()))
                .repaymentDate(stagePlan.getHbRepaidTime())
                .ext(JSONObject.toJSONString(ext))
                .cardNo(stageOrder.getLendCardNo())
                .build();
        haiercashIncomeNotifyService.createIncomeNotifyAndRun(incomeNotify);
    }


    private StagePlanExample createStagePlanExample(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString()).andRepayDateLessThan(date)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }
}
