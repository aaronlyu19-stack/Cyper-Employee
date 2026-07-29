package cn.caijiajia.fundcore.service.fundcore.batch.qinno;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class QinnoBankPushCompService extends LimitQueryService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private TransLogMapper transLogMapper;
    @Autowired
    private Configs configs;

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
                .andRepayDateLessThanOrEqualTo(new DateTime(date).minusDays(3).withTimeAtStartOfDay().toDate())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    private void newPipelineTask(StagePlan stagePlan) {

        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                .andSubTransTypeIn(Lists.newArrayList("NOTIFY_FUND_MARGIN"))
                .andBeginStageEqualTo(stagePlan.getStageNo());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        Integer marginHour = (Integer)configs.getBankProperties().get(BankEnum.QINNOBANK.toString()).get("marginHour");
        Integer marginMinute = (Integer)configs.getBankProperties().get(BankEnum.QINNOBANK.toString()).get("marginMinute");
        if (CollectionUtils.isNotEmpty(transLogs) ||
                LocalTime.now().getHour() > marginHour || (LocalTime.now().getHour() == marginHour && LocalTime.now().getMinute() >= marginMinute)) {
            //去除已经发起代偿的 || 超过8：30之后的不发起代偿
            return;
        }
        String bizSerial = UUID.randomUUID().toString();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());

        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList(RepayReq.StagePlanBo.builder()
                .stageOrderNo(stageOrder.getStageOrderNo())
                .totalStage(stageOrder.getTotalStage())
                .stage(stagePlan.getStageNo())
                .build());

        RepayTransBo bo = RepayTransBo.builder()
                .bank(BankEnum.QINNOBANK.name())
                .assetId(stageOrder.getAssetId())
                .bizSerial(bizSerial)
                .repayReq(RepayReq.builder().orderNo(stageOrder.getStageOrderNo())
                        .uid(stageOrder.getUid())
                        .stagePlans(stagePlans)
                        .bizSerial(bizSerial)
                        .build())
                .dataJson(new JSONObject())
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .isMargin(true)
                .isOverDue(false) //非逾期
                .stagePlans(Lists.newArrayList(stagePlan))
                .stageNoList(Lists.newArrayList(stagePlan.getStageNo()))
                .repayDate(new Date())
                .build();
        log.info("创建同步还款业务流{}", JSONObject.toJSONString(bo));
        String bsKey = "fundcore_qinno_margin";
        bizFlowFactory.createBizFlow(bsKey, bizSerial, new HashMap<>(), bo);
    }
}
