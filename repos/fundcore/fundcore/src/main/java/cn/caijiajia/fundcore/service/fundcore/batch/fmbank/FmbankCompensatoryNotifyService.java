package cn.caijiajia.fundcore.service.fundcore.batch.fmbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;

@Slf4j
@Service
public class FmbankCompensatoryNotifyService extends LimitQueryService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ValidationLogService validationLogService;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private Configs configs;
    @Autowired
    private RepayDetailLogMapper repayDetailLogMapper;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Override
    public Integer getCount(Date date) {
        return repayDetailLogMapper.countByExample(createRepayDetailLogExample(date));
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        RepayDetailLogExample repayDetailLogExample = createRepayDetailLogExample(date);
        //增加created_at 条件查询字段作为排序字段,避免根据id排序导致索引失效,进行全表扫描
        repayDetailLogExample.setOrderByClause("created_at ,id limit " + begin + "," + limit);
        List<RepayDetailLog> repayDetailLogs = repayDetailLogMapper.selectByExample(repayDetailLogExample);
        Map<String, List<Tuple<String, RepayDetailLog>>> listMap = repayDetailLogs.stream()
                .map(repayLog -> {
                    Tuple<String, RepayDetailLog> tuple = new Tuple(
                            repayLog.getStageOrderNo() + "#" + repayLog.getStageNo(),
                            repayLog);
                    return tuple;
                }).collect(groupingBy(Tuple::getLeft));
        for (Map.Entry<String, List<Tuple<String, RepayDetailLog>>> entry : listMap.entrySet()) {
            compensatoryNotify(entry.getKey(), entry.getValue(), date);
        }

    }

    @Override
    public Integer limit() {
        return 500;
    }

    public void execute(Date date) {
        execute0(date);
    }

    private RepayDetailLogExample createRepayDetailLogExample(Date execDt) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        repayDetailLogExample.createCriteria().andCreatedAtBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate()).andFundEqualTo(BankEnum.FMBANK.name());
        return repayDetailLogExample;
    }

    private void compensatoryNotify(String key, List<Tuple<String, RepayDetailLog>> entry, Date handleDate) {
        List<String> orderNoAndStage = Splitter.on("#").splitToList(key);
        String orderNo = orderNoAndStage.get(0);
        Integer stageNo = Integer.valueOf(orderNoAndStage.get(1));

        StagePlan stagePlanByStage = stagePlanService.getStagePlanByStage(orderNo, stageNo);
        boolean isPayOff = Objects.equals(stagePlanByStage.getHbStatus(), StagePlanStatusEnum.PAY_OFF.name());

        Integer principle = entry.stream()
                .map(tuple -> tuple.getRight())
                .map(repayDetail -> repayDetail.getPrinciple())
                .reduce(Math::addExact)
                .orElse((0));
        Integer interest = entry.stream()
                .map(tuple -> tuple.getRight())
                .map(repayDetail -> repayDetail.getInterest())
                .reduce(Math::addExact)
                .orElse((0));

        if (isPayOff) {
            List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(orderNo, stageNo);
            principle = repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum();
            interest = repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum();
        }

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        List<ValidationLog> validationLogList = validationLogService.getAllSuccessCardByUid(stageOrder.getUid());
        Map<String, Object> bankMap = configs.getBankProperties().get(stageOrder.getFund());
        String bsKey = bankMap.get("notifyBskey").toString();
        // 资方业务流输入项
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(stageOrder.getFund());
        String bizSerial = UUID.randomUUID().toString();
        List<RepayReq.StagePlanBo> stagePlanBos = buildStagePlans(principle, interest, stageOrder, stageNo);
        RepayReq req = RepayReq.builder()
                .uid(stageOrder.getUid())
                .orderNo(orderNo)
                .stagePlans(stagePlanBos)
                .bank(stageOrder.getFund())
                .bizSerial(bizSerial)
                .repayTotal(principle + interest)
                .build();

        Integer gracePeriod = fundConfigService.getGracePeriod(stageOrder.getFund(), stageOrder.getAssetId());

        boolean isMargin = stagePlanByStage.getIsMargin() != null && stagePlanByStage.getIsMargin();
        if (!isMargin && !fundConfigService.isMargin(stagePlanByStage, gracePeriod, new Date())) {
            return;
        }

        JSONObject dataJson = new JSONObject();
        dataJson.put("stageOrder", stageOrder);
        dataJson.put("validationLogList", validationLogList);
        dataJson.put("isPayOff", isPayOff);

        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                .bizSerial(bizSerial)
                .bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId())
                .repayReq(req)
                .deductChannel(stageOrder.getFund())
                .orderNo(orderNo)
                .uid(stageOrder.getUid())
                .stageNoList(stagePlanBos.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                .repayDate(entry.get(0).getRight().getCreatedAt())
                .dataJson(dataJson)
                .stagePlans(Lists.newArrayList(stagePlanByStage))
                .build();
        bizFlowFactory.runBizFlow(stageOrder.getFund(), bsKey, bizSerial, facts, bo);
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(Integer principle, Integer interest, StageOrder stageOrder, Integer stageNo) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        stagePlans.add(RepayReq.StagePlanBo.builder()
                .stageOrderNo(stageOrder.getStageOrderNo())
                .stage(stageNo) //期次数
                .totalStage(stageOrder.getTotalStage()) //总期数
                .principal(principle) //本金
                .interest(interest) // 利息
                .totalAmount(principle + interest) //应还总金额
                .build());
        return stagePlans;
    }


}
