package cn.caijiajia.repayengine.service.repaytrial.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentStagePlanItemService;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.IRepayTrialBillRepository;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend.*;
import cn.caijiajia.repayengine.service.repaytrial.repository.impl.RepayTrialBillUtils;
import cn.caijiajia.repayengine.service.repaytrial.util.RepayTrialResultBuilder;
import cn.caijiajia.repayengine.service.trial.IRepayTrialPerformer;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
@Slf4j
@Service
public class RepayCommonTrialServiceImpl implements IRepayCommonTrialService {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepayTrialBillRepository repayTrialBillRepository;

    @Autowired
    private IRepayTrialPerformer repayTrialPerformer;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;
    @Autowired
    private IRepaymentStagePlanItemService repaymentStagePlanItemService;


    /**
     * 还款试算3.0（分期制）
     *
     * @param repaymentBill
     * @param repayApplyBo
     * @return 将fc试算结果转换成re的数据结构
     */
    @Override
    public RepayTrialV3Resp repayTrialV3(BaseRepaymentBill repaymentBill, RepayApplyBo repayApplyBo,String sceneCode) {
        List<StagePlanItem> stagePlanItemList = Lists.newArrayList();
        repaymentBill.getStageOrderItemList().forEach(stageOrderItem ->
                stagePlanItemList.addAll(stageOrderItem.getStagePlanItemList()));

        //组装入账试算需要的对象，RepayTrialBoV3 为试算环节内部使用，不需要对外部节点暴漏，不要放在 RepayApplyContext
        RepayTrialBoV3 repayTrialBo = RepayTrialBoV3.builder()
                .uid(repayApplyBo.getUid())
                .bizSerial(repaymentBill.getRepaymentBillNo())
                .repayDate(repayApplyBo.getRepayApplyDate())
                .repayReqAmount(repaymentBill.getRepayAmount())
                .stageOrderWrapperList(RepayTrialBillUtils.convert2StageOrderWrapperList(stagePlanItemList, repayApplyBo))
                .repayCategory(RepayCategory.STAGE)
                .extraMap(repayApplyBo.getExtInfoMap())
                .stagePlanRepayComponentList(refreshRepayComponentList(repayApplyBo, stagePlanItemList))
                .sceneCode(sceneCode)
                .build();
        repayTrialPerformer.repayTrial4Stage(repayTrialBo);
        return buildRepayTrialV3Resp(repayTrialBo);
    }

    private List<StagePlanRepayComponent> refreshRepayComponentList(RepayApplyBo repayApplyBo, List<StagePlanItem> stagePlanItemList) {
        if (repayApplyBo == null || CollectionUtils.isEmpty(repayApplyBo.getPayToolItemList())) {
            return null;
        }
        //非分润类资方主动还款、线下还款、人工扣款在还款试算环节无须设置"资方入账明细"。仅批扣（资方回灌）时需要设置资方入账明细（从回灌信息扩展域获取）
        if (repayApplyBo.getPayToolItemList().stream().noneMatch(item -> PayType.isSuccessRecharge(item.getPayType()))) {
            return null;
        }

        //中原批扣回灌将此成分金额入参，如不入参，则进行查询。
        if (MapUtils.isNotEmpty(repayApplyBo.getExtInfoMap()) && StringUtils.isNotBlank(repayApplyBo.getExtInfoMap().get(CommonConst.STAGE_PLAN_COMPONENT_LIST))) {
            List<StagePlanRepayComponent> repayComponents = JSONArray.parseArray(repayApplyBo.getExtInfoMap().get(CommonConst.STAGE_PLAN_COMPONENT_LIST), StagePlanRepayComponent.class);
            //校验分期成分。
            checkStagePlanRepayComponent(stagePlanItemList, repayComponents);
            //放进bo，入账时无需再次进行查询。
            repayApplyBo.setStagePlanRepayComponentList(repayComponents);
            return repayApplyBo.getStagePlanRepayComponentList();
        }
        //美团api回灌数据不应执行以下逻辑，
        if (repayApplyBo.getPayToolItemList().stream().anyMatch(item -> PayType.isMeiTuanPay(item.getPayType()))) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_COMPONENT_ERROR);
        }
        StagePlanItem stagePlanItem = stagePlanItemList.get(0);
        CommonRepayTrialResp commonRepayTrialResp = getComponentAmount(stagePlanItem.getAssetBank().name(), stagePlanItem.getStageOrderNo(), repayApplyBo.getPayToolItemList().get(0).getPayInstrumentNo());
        List<StagePlanRepayComponent> stagePlanRepayComponentList = repayTrialV3Tool.convert2RepayComponentList(commonRepayTrialResp);
        //校验分期成分。
        checkStagePlanRepayComponent(stagePlanItemList, stagePlanRepayComponentList);
        //放进bo，入账时无需再次进行查询。
        repayApplyBo.setStagePlanRepayComponentList(stagePlanRepayComponentList);
        return stagePlanRepayComponentList;
    }

    private void checkStagePlanRepayComponent(List<StagePlanItem> stagePlanItemList, List<StagePlanRepayComponent> repayComponents) {
        if (CollectionUtils.isEmpty(repayComponents)) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_COMPONENT_ERROR);
        }
        Map<Integer, List<StagePlanRepayComponent>> repayComponentsByStageNpMap = repayComponents.stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStageNo));
        if (stagePlanItemList.size() != repayComponentsByStageNpMap.size()) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_COMPONENT_ERROR);
        }
        stagePlanItemList.forEach(item -> {
            Integer stageNo = (int) item.getStageNo();
            if (!repayComponentsByStageNpMap.containsKey(stageNo)) {
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_COMPONENT_ERROR);
            }
            if (CollectionUtils.isEmpty(repayComponentsByStageNpMap.get(stageNo).get(0).getRepayComponentInfoList())) {
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_COMPONENT_ERROR);
            }
        });
    }


    private RepayTrialV3Resp buildRepayTrialV3Resp(RepayTrialBoV3 repayTrialBo) {
        List<RepayTrialV3Resp.StageOrderRepayComponent> stageOrderRepayComponentList = Lists.newArrayList();
        repayTrialBo.getOrderRepayTrialList().forEach(orderRepayTrial -> {
            RepayTrialV3Resp.StageOrderRepayComponent stageOrderRepayComponent = RepayTrialV3Resp.StageOrderRepayComponent.builder().build();
            stageOrderRepayComponent.setStageOrderNo(orderRepayTrial.getStageOrderNo());
            stageOrderRepayComponent.setRepayAmount(orderRepayTrial.getOrderRepayAmount());
            stageOrderRepayComponent.setRebateAmount(orderRepayTrial.getOrderRebateAmount());
            stageOrderRepayComponent.setEarlySettleType(orderRepayTrial.getEarlySettleTypeEnum());
            stageOrderRepayComponent.setRealTotEarlySettleFee(orderRepayTrial.getRealTotEarlySettleFee());
            stageOrderRepayComponent.setRealTotCouponDownAmt(orderRepayTrial.getRealTotCouponDownAmt());
            List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList = Lists.newArrayList();
            orderRepayTrial.getPlanRepayTrialList().forEach(planRepayTrial -> {

                RepayTrialV3Resp.StagePlanRepayComponent stagePlanComponent = RepayTrialV3Resp.StagePlanRepayComponent.builder()
                        .stageOrderNo(planRepayTrial.getStageOrderNo())
                        .stageNo(planRepayTrial.getStageNo())
                        .stagePlanNo(planRepayTrial.getStagePlanNo())
                        .planRepayAmount(planRepayTrial.getPlanRepayAmount())
                        .planAllPayOff(planRepayTrial.getPlanAllPayOff())
                        .repayScene(planRepayTrial.getRepayScene())
                        .rechargeType(planRepayTrial.getRechargeType())
                        .repayComponentInfoList(planRepayTrial.getRepayComponentInfo().stream()
                                .filter(repayComponentInfo -> repayComponentInfo.getComponentsEnum() != ComponentsEnum.AMOUNT)
                                .collect(Collectors.toList()))
                        .subRepayComponentInfo(CollectionUtils.isEmpty(planRepayTrial.getSubRepayComponentInfo()) ?
                                Lists.newArrayList() : planRepayTrial.getSubRepayComponentInfo().stream()
                                .filter(repayComponentInfo -> repayComponentInfo.getComponentsEnum() != null)
                                .collect(Collectors.toList()))
                        .build();

                stagePlanRepayComponentList.add(stagePlanComponent);
            });
            stageOrderRepayComponent.setStagePlanRepayComponentList(stagePlanRepayComponentList);
            stageOrderRepayComponentList.add(stageOrderRepayComponent);
        });


        return RepayTrialV3Resp.builder()
                .repayAmount(repayTrialBo.getRepayRespAmount())
                .rebateAmount(repayTrialBo.getRebateRespAmount())
                .refundAmount(repayTrialBo.getRefundRespAmount())
                .stageOrderRepayComponentList(stageOrderRepayComponentList)
                .repayTrialOrderConfigs(repayTrialBo.getRepayTrialConfig())
                .build();
    }

    @Override
    public void saveTrialResultV3(RepayTrialBoV3 repayTrialBo) {
        RepayTrialBill repayTrialBill = RepayTrialBill.builder()
                .repayTrialBillNo(repayTrialBo.getRepayApplyNo())
                .uid(repayTrialBo.getUid())
                .repayApplyNo(repayTrialBo.getRepayApplyNo())
                .repaymentBillNo(CommonConst.CHAR_SEPARATOR_BAR)
                .repayWay(repayTrialBo.getRepayWay())
                .repayCategory(repayTrialBo.getRepayCategory())
                //.trialRequest(RepayTrialResultBuilder.buildFromTrialV3Request(repaymentBill.getStageOrderItemList()))
                .trialRequest(RepayTrialRequest.builder().stageOrderInfoList(Lists.newArrayList()).build())
                //.earlySettle(randomEarlySettle(repayTrialV3Resp))
                .trialResultAmount(NumberUtils.longValue(repayTrialBo.getRepayRespAmount()))
                .trialResultComponent(RepayTrialResultComponent.builder().stageOrderRepayComponentList(Lists.newArrayList()).build())
//                .loanTrialResult(RepayTrialResultBuilder.buildFromLoanStageOrder(repayTrialBo.getStageOrderWrapperList()))
                .loanTrialResult(new RepayTrialLoanResult())
                .bgwTrialResult(new RepayTrialBgwResult())
                .extInfo(RepayTrialBillExtend.builder()
                        .repayTrialConfigsMap(repayTrialBo.getRepayTrialConfig())
                        .build())
                .build();

        repayTrialBill.setRepayContractNo(CommonConst.CHAR_SEPARATOR_BAR);
        try {
            repayTrialBillRepository.insert(repayTrialBill);
        } catch (DuplicateKeyException e) {
            RE_LOG.warn(e, LogPayLoad.of("分账单repayTrialBill持久化发生异常，插入重复", repayTrialBill));
        } catch (Exception e) {
            RE_LOG.error(e, LogPayLoad.of("分账单repayTrialBill持久化发生异常", repayTrialBill));
            throw e;
        }
    }

    @Override
    public void saveTrialResultV3(BaseRepaymentBill repaymentBill, RepayTrialV3Resp repayTrialV3Resp, List<StageOrderWrapper> stageOrderWrapperList, RepayApplyBo repayApplyBo) {
        //TODO stageOrderWrapperList 参数无使用，后续可清理

        RepayTrialBill repayTrialBill = RepayTrialBill.builder()
                .repayTrialBillNo(repaymentBill.getRepaymentBillNo())
                .uid(repaymentBill.getUid())
                .repayApplyNo(repaymentBill.getRepayApplyNo())
                .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                .repayWay(repayApplyBo.getRepayWay())
                .repayCategory(repayApplyBo.getRepayCategory() == null ? RepayCategory.STAGE : repayApplyBo.getRepayCategory())
                .trialRequest(RepayTrialResultBuilder.buildFromTrialV3Request(repaymentBill.getStageOrderItemList()))
                .earlySettle(fetchEarlySettle(repayTrialV3Resp))
                .trialResultAmount(NumberUtils.longValue(repayTrialV3Resp.getRepayAmount()))
                .trialResultComponent(RepayTrialResultComponent.builder()
                        .stageOrderRepayComponentList(repayTrialV3Resp.getStageOrderRepayComponentList())
                        .build())
                .loanTrialResult(new RepayTrialLoanResult())
                .bgwTrialResult(new RepayTrialBgwResult())
                .extInfo(RepayTrialBillExtend.builder()
                        .repayTrialConfigsMap(repayTrialV3Resp.getRepayTrialOrderConfigs())
                        .build())
                .build();

        repayTrialBill.setRepayContractNo(repayTrialBill.getTrialRequest().getStageOrderInfoList().stream()
                .map(RepayTrialRequest.StageOrderInfo::getStageOrderNo).findFirst()
                .orElseThrow(() -> REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY, JSON.toJSONString(repayTrialBill.getTrialRequest()))));
        try {
            repayTrialBillRepository.insert(repayTrialBill);
        } catch (DuplicateKeyException e) {
            RE_LOG.warn(e, LogPayLoad.of("分账单clearingBill持久化发生异常，插入重复", repayTrialBill));
        } catch (Exception e) {
            RE_LOG.error(e, LogPayLoad.of("分账单clearingBill持久化发生异常", repayTrialBill));
            throw e;
        }
    }

    /**
     * 选取订单的提前结清状态，多订单时，该字段为null
     */
    private Boolean fetchEarlySettle(RepayTrialV3Resp repayTrialV3Resp) {
        if (repayTrialV3Resp.getStageOrderRepayComponentList().size() != 1) {
            return null;
        }
        return repayTrialV3Resp.getStageOrderRepayComponentList().get(0).getEarlySettleType() == EarlySettleTypeEnum.ALL_EARLY_SETTLE;
    }

    @Override
    public void saveTrialResult(BaseRepaymentBill repaymentBill, RepayTrialReq repayTrialReq, RepayTrialResp repayTrialResp, List<StageOrderWrapper> stageOrderWrapperList, RepayApplyBo repayApplyBo) {
        RepayTrialBill repayTrialBill = RepayTrialBill.builder()
                .repayTrialBillNo(repaymentBill.getRepaymentBillNo())
                .uid(repaymentBill.getUid())
                .repayApplyNo(repaymentBill.getRepayApplyNo())
                .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                .repayWay(repayApplyBo.getRepayWay())
                .repayCategory(RepayCategory.STAGE)
                .trialRequest(RepayTrialResultBuilder.buildFromTrialRequest(repayTrialReq.getStageRepayTrialList()))
                .earlySettle(repaymentBill.fetchExtInfo().getEarlySettle())
                .trialResultAmount(NumberUtils.longValue(repayTrialResp.getRepayAmount()))
                .trialResultComponent(RepayTrialResultComponent.builder()
                        .stagePlanRepayComponentList(repayTrialResp.getStagePlanRepayComponentList())
                        .repayComponentInfoList(RepayTrialResultBuilder.buildByExtend(repaymentBill.fetchExtInfo()))
                        .build())
                .loanTrialResult(RepayTrialResultBuilder.buildFromLoanStageOrder(stageOrderWrapperList))
                .bgwTrialResult(RepayTrialBgwResult.builder().stagePlanInfoList(repayTrialResp.getStagePlanInfoByDockingList()).build())
                .extInfo(new RepayTrialBillExtend())
                .build();

        repayTrialBill.setRepayContractNo(repayTrialBill.getTrialRequest().getStageOrderInfoList().stream()
                .map(RepayTrialRequest.StageOrderInfo::getStageOrderNo).findFirst()
                .orElseThrow(() -> REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY, JSON.toJSONString(repayTrialBill.getTrialRequest()))));
        try {
            repayTrialBillRepository.insert(repayTrialBill);
        } catch (DuplicateKeyException e) {
            RE_LOG.warn(e, LogPayLoad.of("分账单clearingBill持久化发生异常，插入重复", repayTrialBill));
        } catch (IllegalArgumentException e) {
            RE_LOG.error(e, LogPayLoad.of("分账单clearingBill持久化发生异常", repayTrialBill));
            throw e;
        }
    }

    /**
     * 根据业务主键查询
     */
    @Override
    public List<RepayTrialBill> selectByRepayApplyNo(String repayApplyNo) {
        return repayTrialBillRepository.selectByRepayApplyNo(repayApplyNo);
    }

    /**
     * 根据业务主键查询唯一的还款试算单，要求一定能获取到
     */
    @Override
    public RepayTrialBill safetyGetOneByTrialBillNo(String trialBillNo) {
        List<RepayTrialBill> repayTrialBillList = repayTrialBillRepository.selectByRepayTrialBillNo(trialBillNo);
        if (CollectionUtils.size(repayTrialBillList) != 1) {
            throw REExceptionUtils.newClientException(ErrorCode.TRIAL_BILL_NOT_FOUND, trialBillNo);
        }
        return repayTrialBillList.get(0);
    }

    /**
     * 根据还款单号获取还款试算明细，
     * 本方法返回
     * @param repayTrialBill
     * @param repaymentBillNo
     * @return
     */
    @Override
    public RepayTrialBill filterCurrRepatTrialBill(RepayTrialBill repayTrialBill, String repaymentBillNo) {
        if(StringUtils.equals(repayTrialBill.getRepaymentBillNo(),repaymentBillNo)){
            return repayTrialBill;
        }
        List<RepaymentStagePlanItem> stagePlanItemList = repaymentStagePlanItemService.getByOrderNoAndRepaymentBillNo(Lists.newArrayList(repaymentBillNo), null);
        List<String> stagePlanNoList = stagePlanItemList.stream().map(RepaymentStagePlanItem::getStagePlanNo).collect(Collectors.toList());

        List<RepayTrialV3Resp.StageOrderRepayComponent> repayComponentList = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList().stream().filter(stageOrderRepayComponent -> {
            List<RepayTrialV3Resp.StagePlanRepayComponent> planRepayComponentList = stageOrderRepayComponent.getStagePlanRepayComponentList().stream().
                    filter(stagePlanRepayComponent -> stagePlanNoList.contains(stagePlanRepayComponent.getStagePlanNo()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(planRepayComponentList)) {
                stageOrderRepayComponent.setStagePlanRepayComponentList(planRepayComponentList);
                stageOrderRepayComponent.setRepayAmount(planRepayComponentList.stream().mapToInt(RepayTrialV3Resp.StagePlanRepayComponent::getPlanRepayAmount).sum());
                return true;
            }
            return false;
        }).collect(Collectors.toList());
        RepayTrialBill targetRepayTrialBill = JSON.parseObject(JSON.toJSONString(repayTrialBill),RepayTrialBill.class);;
        targetRepayTrialBill.getTrialResultComponent().setStageOrderRepayComponentList(repayComponentList);
        targetRepayTrialBill.setTrialResultAmount(NumberUtils.longValue(repayComponentList.stream().mapToInt(RepayTrialV3Resp.StageOrderRepayComponent::getRepayAmount).sum()));
        return targetRepayTrialBill;
    }

    private CommonRepayTrialResp getComponentAmount(String bankName, String orderNo, String deductBillNo) {
        // 获取资方入账成分金额
        CommonRepayTrialReq req = CommonRepayTrialReq.builder()
                .bank(bankName)
                .orderNo(orderNo)
                .build();
        if (StringUtils.isNotBlank(deductBillNo)) {
            Map<String, Object> extParam = Maps.newHashMap();
            extParam.put(CommonConst.REPAY_BIZ_SERIAL, deductBillNo);
            req.setExt(extParam);
        }
        CommonRepayTrialResp resp = bankGateWayClient.commonTrial(req);
        if (resp == null || CollectionUtils.isEmpty(resp.getBalanceItemList())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_COMPONENT_ERROR);
        }
        return resp;
    }
}
