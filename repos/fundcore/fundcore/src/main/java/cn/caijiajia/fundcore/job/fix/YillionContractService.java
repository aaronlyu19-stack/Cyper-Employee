package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.ContractLogExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.mapper.ContractLogMapper;
import cn.caijiajia.fundcore.service.fundcore.batch.AbstractLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2021-08-13.
 */
@Slf4j
@Service
public class YillionContractService extends AbstractLimitQueryService {

    private static final List<String> CONTRACT_NAME = Lists.newArrayList("ylyh_wtdbht", "ylyh_wtdbht_ylc");

    /**
     * 异步业务流
     */
    private static final String FUNDCORE_FILE_COLLECT_TRANSFER = "fundcore_file_collect_transfer";


    @Autowired
    private ContractLogMapper contractLogMapper;

    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Autowired
    private ESignProducer eSignProducer;

    @Autowired
    private ContractLogService contractLogService;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public Integer getCount(Date date) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andCreatedAtBetween(new DateTime(date).withTimeAtStartOfDay().toDate(),
                new DateTime(date).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate()).andContractNameIn(Lists.newArrayList("ylyh_wtdbht", "ylyh_wtdbht_ylc"));
        return contractLogMapper.countByExample(contractLogExample);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        ContractLogExample contractLogExample = new ContractLogExample();
        contractLogExample.createCriteria().andCreatedAtBetween(new DateTime(date).withTimeAtStartOfDay().toDate(),
                new DateTime(date).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate()).andContractNameIn(Lists.newArrayList("ylyh_wtdbht", "ylyh_wtdbht_ylc"));
        contractLogExample.setOrderByClause("id limit " + begin + "," + limit);
        List<ContractLog> contractLogs = contractLogMapper.selectByExample(contractLogExample);

        if (CollectionUtils.isNotEmpty(contractLogs)) {
            log.info("{}亿联担保协议开始补传, 总数量:{}", DateUtils.dateToString(date, DateStyle.YYYYMMDD), contractLogs.size());
//            List<Integer> collect = contractLogs.stream().map(ContractLog::getId).collect(Collectors.toList());
//            updateContractState(collect);
            List<StageOrder> stageOrderList = queryOrderListByOrderNos(contractLogs.stream().map(ContractLog::getContractSerial).collect(Collectors.toList()));
//            sendEsign(stageOrderList, date);
            rePushWarrantContract(stageOrderList);
        }
    }

    public void rePushWarrantContract(List<StageOrder> stageOrderList) {
        List<BfFlowParam> params = new ArrayList<>(stageOrderList.size());
        stageOrderList.forEach(order -> {
            LendForm lendForm = new LendForm();
            lendForm.setUid(order.getUid());
            lendForm.setBank(order.getFund());
            lendForm.setAssetId(order.getAssetId());
            lendForm.setStageOrderNo(order.getStageOrderNo());
            lendForm.setBizSerial(order.getBizSerial());
            JSONObject dataJson = new JSONObject();
            dataJson.put("yillionRePushWarrant", true);

            LendTransBo lendTransBo = LendTransBo.builder()
                    .bizSupport(BizSupportEnum.LEND)
                    .bank(order.getFund())
                    .lendProcess(LendProcessParam.builder()
                            .applyNo(order.getTransSerial())
                            .build())
                    .dataJson(dataJson)
                    .lendForm(lendForm)
                    .build();

            params.add(BfFlowParam.builder()
                    .bsKey(FUNDCORE_FILE_COLLECT_TRANSFER)
                    .facts(Maps.newHashMap())
                    .bo(lendTransBo)
                    .bizSerial("RE_PUSH_WARRANT_" + order.getStageOrderNo() + "_" + sequenceUtil.getSequenceValue())
                    .build());
        });

        bizFlowFactory.createBizFlowBatch(params);
    }

//    private void updateContractState(List<Integer> collect) {
//        ContractLog contractLog = new ContractLog();
//        contractLog.setState(ESignStateEnum.INIT.name());
//        ContractLogExample contractLogExample = new ContractLogExample();
//        contractLogExample.createCriteria().andIdIn(collect);
//        contractLogMapper.updateByExampleSelective(contractLog, contractLogExample);
//    }

    @Override
    public Integer limit() {
        return 1000;
    }

    public void execute(Date date) {
        execute0(date);
    }


    public void sendEsign(List<StageOrder> stageOrderList, Date date) {
        List<EsignMsg> esignMsgs = new ArrayList<>();
        stageOrderList.forEach(stageOrder -> {
            try {
                LendForm lendForm = new LendForm();
                lendForm.setBank(stageOrder.getFund());
                lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
                lendForm.setAssetId(stageOrder.getAssetId());
                lendForm.setDebitCardNo(stageOrder.getLendCardNo());
                lendForm.setUid(stageOrder.getUid());
                LendTransBo lendTransBo = LendTransBo.builder()
                        .lendForm(lendForm)
                        .lendProcess(LendProcessParam.builder()
                                .applyNo(stageOrder.getTransSerial())
                                .build())
                        .bank(stageOrder.getFund())
                        .build();
                EsignMsg esignMsg = buildEsignParam(lendTransBo, stageOrder, date);
                log.info("{}亿联构建发送协议:{}", stageOrder.getUid(), JSONObject.toJSONString(esignMsg));
                esignMsgs.add(esignMsg);
            } catch (Exception e) {
                log.warn("{}亿联构建发送协议失败:{}", stageOrder.getUid(), e);
            }
        });

        log.info("{}开始发送协议:{}", DateUtils.dateToString(date, DateStyle.YYYYMMDD), esignMsgs.size());
        eSignProducer.sendESignMessage(esignMsgs);
    }


    public EsignMsg buildEsignParam(LendTransBo lendTransBo, StageOrder stageOrder, Date date) {
        List<String> resourceNames = Lists.newArrayList(
                "contractNoNew",
                "bankCreditNo",
                "userName",
                "userIdNo",
                "userMobile",
                "loanNo",
                "principle",
                "stage",
                "repayCardName",
                "repayCardNo",
                "contactAddr",
                "userEmail"
        );
        Map<String, Object> resources = resourceMappingTool.selectResource(lendTransBo, resourceNames);

        // 获取保单费用
//        Map<String, String> map = new HashMap<>();
//        map.put("uid", lendTransBo.getLendForm().getUid());
//        map.put("orderNo", lendTransBo.getLendForm().getStageOrderNo());
//        map.put("includePlan", "true");
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        Integer warrantyFee = 0;
//        if (null != loanOrdersInfo
//                && org.apache.commons.collections.CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())
//                && loanOrdersInfo.getOrdersInfoList().get(0).getCouponWarrantyFeeDownAmount() != null
//                && loanOrdersInfo.getOrdersInfoList().get(0).getOriginalOrderWarrantyFee() != null
//        ) {
//            warrantyFee = loanOrdersInfo.getOrdersInfoList().get(0).getOriginalOrderWarrantyFee() - loanOrdersInfo.getOrdersInfoList().get(0).getCouponWarrantyFeeDownAmount();
//        } else {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "保费获取失败");
//        }
        Integer  warrantyFee = resourceMappingTool.getWarrantyFeeNew(lendTransBo.getLendForm().getUid(),lendTransBo.getLendForm().getStageOrderNo());
        resources.put("shuhefuwufeiall", new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP));
        resources.put("signDay", DateUtils.dateToString(date, DateStyle.YYYY_MM_DD_CN));

        List<ContractLog> contractLogs = contractLogService.selectByOrderNoAndTemplateCodes(lendTransBo.getLendForm().getStageOrderNo(), CONTRACT_NAME);

        return EsignMsg.builder().bizSerial(lendTransBo.getLendForm().getStageOrderNo())
                .borrowerUid(lendTransBo.getLendForm().getUid())
                .param(resources)
                .templateCode(contractLogs.get(0).getContractName())
                .repair("true")
                .build();
    }

    public List<StageOrder> queryOrderListByOrderNos(List<String> orderNos) {
        return stageOrderService.queryOrders(orderNos);
    }

    public void handleByOrderNos(List<String> stringList) {
        for (String orderNo : stringList) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            fixYillionShrinkPlan(order);
        }
    }

    private void fixYillionShrinkPlan(StageOrder order) {
        List<StagePlan> localPlans = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
        int planPrincipal = localPlans.stream().mapToInt(StagePlan::getPrincipal).sum();
        if (!Objects.equals(order.getAmount(), planPrincipal)) {
            JSONObject reqJson = new JSONObject();
            reqJson.put(GwParamKeyConstant.LOAN_NO, order.getLoanReceiptNo());
            RepayPlanStoreResult result = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.REPAY_PLAN_QUERY,
                    JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
            if (result != null && StatusEnum.SUCCESS == result.getStatus() && CollectionUtils.isNotEmpty(result.getPlans())) {
                List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                plans.sort(Comparator.comparingInt(RepayPlanStoreResult.RepayPlan::getStageNo));
                localPlans.sort(Comparator.comparingInt(StagePlan::getStageNo));
                if (plans.size() != localPlans.size()) {
                    StagePlan stagePlan = localPlans.get(plans.size() - 1);
                    Integer shrinkPlanPrincipal = order.getAmount() - (planPrincipal - stagePlan.getPrincipal());
                    StagePlan updatePlan = new StagePlan();
                    updatePlan.setId(stagePlan.getId());
                    updatePlan.setPrincipal(shrinkPlanPrincipal);
                    stagePlanService.updateByPrimaryKeySelective(updatePlan);
                }
            }
        }
    }

    public void handleByBizDate(String externalData) {
        String[] splitDate = externalData.split("-");
        Date beginDate = DateUtils.stringToDate(splitDate[0].trim(), DateStyle.YYYYMMDD);
        Date endDate = DateUtils.stringToDate(splitDate[1].trim(), DateStyle.YYYYMMDD);
        if (beginDate != null && endDate != null && DateTimeComparator.getInstance().compare(beginDate, endDate) <= 0) {
            DateTime begin = new DateTime(beginDate);
            DateTime end = new DateTime(endDate);
            log.info("开始同步日期从{}到{}", beginDate, endDate);
            while (end.isAfter(begin)) {
                handleTaskByDate(begin.withTimeAtStartOfDay().toDate());
                begin = begin.plusDays(1);
            }
        }
    }

    private void handleTaskByDate(Date bizDate) {
        List<StageOrder> ordersByBizDate = stageOrderService.getOrdersByHbStatusAndBizDate(Lists.newArrayList(StagePlanStatusEnum.PAY_OFF.name(), StagePlanStatusEnum.LENDING.name()), bizDate);
        for (StageOrder order : ordersByBizDate) {
            fixYillionShrinkPlan(order);
        }
    }
}
