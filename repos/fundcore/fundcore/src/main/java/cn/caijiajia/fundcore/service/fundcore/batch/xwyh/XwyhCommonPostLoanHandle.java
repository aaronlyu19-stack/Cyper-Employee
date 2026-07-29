package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.fundcore.bo.reconciliation.AssistPlanBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.AbstractLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Created by zhanghao on 2019/8/27.
 */
@Service
public class XwyhCommonPostLoanHandle extends AbstractLimitQueryService {
    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    protected AssistPlanBo buildAssistPlanBo(Map.Entry<String, List<StagePlan>> entry, StageOrder stageOrder, Date date, String bizSerial) {
        return AssistPlanBo.builder().stageOrderNo(stageOrder.getStageOrderNo())
                .xwContractNo(stageOrder.getFundAccountNo())
                .stageNo(Lists.transform(entry.getValue(), StagePlan::getStageNo))
                .stagePlans(entry.getValue())
                .date(date)
                .bizSerial(bizSerial)
                .build();
    }

    protected void newBizFlowTask(List<StagePlan> stagePlans, Date date) {
        Map<String, List<StagePlan>> collect = stagePlans.stream().collect(Collectors.groupingBy(StagePlan::getStageOrderNo));
        for (Map.Entry<String, List<StagePlan>> entry: collect.entrySet()) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(entry.getKey());
            // 通过bizflow去查询loanClient,并更新到表post_loan_status中
            Map<String, String> postLoanStatusBsKey = configs.getPostLoanStatusBsKey();
            String bsKey = postLoanStatusBsKey.get(DbKeyThreadlocalStore.getBankThreadLocal());
            String bizSerial = UUID.randomUUID().toString();
            bizFlowFactory.createBizFlow(bsKey, bizSerial, Maps.newHashMap(), buildAssistPlanBo(entry, stageOrder, date, bizSerial));
        }
    }
}
