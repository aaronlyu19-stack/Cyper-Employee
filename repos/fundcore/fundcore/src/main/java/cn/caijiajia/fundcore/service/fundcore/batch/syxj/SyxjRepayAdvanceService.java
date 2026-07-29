package cn.caijiajia.fundcore.service.fundcore.batch.syxj;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SyxjRepayAdvanceService extends LimitQueryService {
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private Configs configs;

    @Override
    public Integer getCount(Date date) {
        return stagePlanMapper.countByExample(createStagePlanExample(date));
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

    public void execute(Date date) {
        execute0(date);
    }

    private StagePlanExample createStagePlanExample(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateEqualTo(date)
//                .andHbRepaidTimeLessThan(date)
//                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andHbPreStatusEqualTo(RepayCheckEnum.REPAY_ADVANCE.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    private void newPipelineTask(StagePlan stagePlan) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        if (StagePlanStatusEnum.LENDING.toString().equals(stageOrder.getHbStatus())) {
            Map<String, Object> bankMap = configs.getBankProperties().get(stageOrder.getFund());
            String bsKey = bankMap.get("offLineBskey").toString();
            // 资方业务流输入项
            Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(stageOrder.getFund());
            String bizSerial = UUID.randomUUID().toString();
            List<RepayReq.StagePlanBo> stagePlanBos = buildStagePlans(stagePlan);
            JSONObject ext = new JSONObject();
            ext.put("channel", "DOCKING");
            RepayReq req = RepayReq.builder()
                    .uid(stageOrder.getUid())
                    .orderNo(stagePlan.getStageOrderNo())
                    .stagePlans(stagePlanBos)
                    .bank(stageOrder.getFund())
                    .bizSerial(bizSerial)
                    .repayTotal(stagePlan.getActualAmount())
                    .ext(ext)
//                .cardNo(stageOrder.getLendCardNo())
                    .build();

            JSONObject dataJson = new JSONObject();
            dataJson.put("repayBizType", TransType.INCOME.name());

            // 还款上下文
            RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                    .bizSerial(bizSerial)
                    //是否提前结清
                    .settle(Boolean.FALSE)
                    .isMargin(Boolean.FALSE)
                    .bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId())
                    .repayReq(req)
                    .deductChannel(stageOrder.getFund())
                    .orderNo(stagePlan.getStageOrderNo())
                    .uid(stageOrder.getUid())
                    .stageNoList(stagePlanBos.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                    .repayDate(stagePlan.getHbRepaidTime())
                    .dataJson(dataJson)
                    .online(Boolean.FALSE)
                    .build();
            bizFlowFactory.runBizFlow(stageOrder.getFund(), bsKey, bizSerial, facts, bo);
        }
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(StagePlan stagePlan) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        stagePlans.add(RepayReq.StagePlanBo.builder()
                .stageOrderNo(stagePlan.getStageOrderNo())
                .stage(stagePlan.getStageNo()) //期次数
                .totalStage(stagePlan.getTotalStage()) //总期数
                .principal(stagePlan.getPrincipal()) //本金
                .interest(stagePlan.getInterest()) // 利息
                .totalAmount(stagePlan.getTotalAmount()) //应还总金额
                .build());
        return stagePlans;
    }
}
