package cn.caijiajia.fundcore.service.fundcore.batch.fmbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.RepayPlan;
import cn.caijiajia.fundcore.domain.RepayPlanExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.RepayPlanMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class FmbankFixDataService extends LimitQueryService {
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private RepayPlanMapper repayPlanMapper;

    @Override
    public Integer getCount(Date date) {
        return stagePlanMapper.countByExample(createStagePlanExample(date));
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        stagePlanExample.setOrderByClause("id limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExampleWithBLOBs(stagePlanExample);
        for (StagePlan stagePlan : stagePlans) {
            if (StringUtils.isNotEmpty(stagePlan.getExtraParam()) && stagePlan.getExtraParam().contains("shuheAmount")) {
                updateRepayPlan(stagePlan);
            }
        }
    }

    @Override
    public Integer limit() {
        return 500;
    }

    public void execute(Date date) {
        execute0(date);
    }

    private StagePlanExample createStagePlanExample(Date date) {
        Date endDate = new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andHbRepaidTimeBetween(date, endDate)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    private void updateRepayPlan(StagePlan sp) {
        JSONObject extraParam = JSONObject.parseObject(sp.getExtraParam());
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria()
                .andStageOrderNoEqualTo(sp.getStageOrderNo())
                .andStageNoEqualTo(sp.getStageNo())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<RepayPlan> repayPlanList = repayPlanMapper.selectByExampleWithBLOBs(repayPlanExample);

        if (CollectionUtils.isNotEmpty(repayPlanList)) {
            RepayPlan repayPlan = repayPlanList.get(0);
            if (StringUtils.isNotEmpty(repayPlan.getExtraComponent())) {
                JSONObject extraComponent = JSONObject.parseObject(repayPlan.getExtraComponent());
                if (!extraComponent.containsKey("shuheAmount") || !extraParam.getInteger("shuheAmount").equals(extraComponent.getInteger("shuheAmount"))) {
                    extraComponent.put("shuheAmount", extraParam.getInteger("shuheAmount"));
                    repayPlan.setExtraComponent(extraComponent.toJSONString());
                    repayPlan.setUpdatedAt(new Date());
                    repayPlanMapper.updateByExampleWithBLOBs(repayPlan, repayPlanExample);
                    log.info("富民服务费修复stageOrderNo:{},extraParam:{}，extraComponent:{}",sp.getStageOrderNo(),sp.getExtraParam(),extraComponent);
                }
            }
        }
    }
}
