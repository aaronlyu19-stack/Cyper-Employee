package cn.caijiajia.accountingoperation.bizflow.manualdeduct.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.bo.manualdeduct.DefaultCardBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionTrailResp;
import cn.caijiajia.accountingoperation.constant.BusinessTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.ReqTypeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.service.CheckCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 试算结果处理
 *
 * @author: moruihai
 * @create: 2021-08-02 19:46
 **/
@Service("manualDeductResultProcess")
@Slf4j
public class ManualDeductTrailResultProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {


    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private CheckCommonService checkCommonService;


    /**
     * 处理手动扣款试算结果
     *
     * @param processContext 流程上下文
     * @param manualDeductContext 手动扣款上下文，包含订单信息、计划信息、试算结果等
     * @return 处理结果
     */
    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        log.debug("process manual deduct trail result, uid={}", manualDeductContext.getUid());
        ManualDeductionTrailResp trailResp = new ManualDeductionTrailResp();
        List<ManualDeductionTrailResp.OrderInfo> orderInfoList = new ArrayList<>();
        Map<String, OrdersInfo> ordersInfoMap = manualDeductContext.getOrdersInfoMap();
        Map<String, OrdersInfo.PlanInfo> planInfoMap = manualDeductContext.getPlanInfoMap();
        Map<String, List<TrailPlanInfoBo>>  trailMap =  manualDeductContext.getTrailPlanInfoBos().stream().collect(Collectors.groupingBy(TrailPlanInfoBo::getOrderNo));
        Map<String, List<CardBo>> orderSupportCardMap = manualDeductContext.getOrderSupportCardMap();
        String channel = manualDeductContext.getOrdersInfoList().get(0).getChannel();
        Map<String, DefaultCardBo> orderDefaultCardMap = manualDeductContext.getOrderDefaultCardMap();

        Integer leftTotalAmount = null;
        Integer leftPrincipal= null;
        Integer leftFee = null;
        Integer leftWarrantyFee = null;
        Integer leftEarlySettleFee = null;
        Integer leftLateFee = null;
        Integer leftPentyFee = null;
        Integer leftCompFee = null;
        Integer leftAmcFee = null;

        for (Map.Entry<String, List<TrailPlanInfoBo>> entry : trailMap.entrySet()) {
            String k = entry.getKey();
            List<TrailPlanInfoBo> v = entry.getValue();
            Map<Integer, AssetLabelDTO> labelMap = queryObtainTag(k, ordersInfoMap.get(k).getAssetId());
            ManualDeductionTrailResp.OrderInfo orderInfo = new ManualDeductionTrailResp.OrderInfo();

            OrdersInfo ordersInfo = ordersInfoMap.get(k);
            orderInfo.setTrailDate(manualDeductContext.getTrailDate());
            orderInfo.setOrderNo(k);
            if(orderDefaultCardMap.get(k) != null){
                orderInfo.setDefaultDebitCardNo(orderDefaultCardMap.get(k).getCardNo());
                orderInfo.setDefaultDebitCardId(orderDefaultCardMap.get(k).getCardId());
            }
            orderInfo.setBusinessType(BusinessTypeEnum.getDescription(ordersInfo.getBusinessType()));
            orderInfo.setChannel(manualDeductCommonService.convertChannelName(ordersInfo.getChannel()));
            orderInfo.setBankName(BankEnum.valueOf(ordersInfo.getBank()).getBankName());
            List<ManualDeductionTrailResp.PlanInfo> planInfoList = new ArrayList<>();
            for (TrailPlanInfoBo item : v) {
                ManualDeductionTrailResp.PlanInfo planInfo = buildPlanInfo(item, planInfoMap, labelMap);
                planInfoList.add(planInfo);
                leftPrincipal = AmountUtil.null2ZeroAdd(leftPrincipal, planInfo.getLeftPrincipal());
                leftFee = AmountUtil.null2ZeroAdd(leftFee, planInfo.getLeftFee());
                leftWarrantyFee = AmountUtil.null2ZeroAdd(leftWarrantyFee, planInfo.getLeftWarrantyFee());
                leftEarlySettleFee = AmountUtil.null2ZeroAdd(leftEarlySettleFee, planInfo.getLeftEarlySettleFee());
                leftLateFee = AmountUtil.null2ZeroAdd(leftLateFee, planInfo.getLeftLateFee());
                leftPentyFee = AmountUtil.null2ZeroAdd(leftPentyFee, planInfo.getLeftPentyFee());
                leftCompFee = AmountUtil.null2ZeroAdd(leftCompFee, planInfo.getLeftCompFee());
                leftAmcFee = AmountUtil.null2ZeroAdd(leftAmcFee, planInfo.getLeftAmcFee());
                leftTotalAmount = AmountUtil.null2ZeroAdd(leftTotalAmount, planInfo.getTotalLeftAmount());

                orderInfo.setLeftPrincipal(AmountUtil.null2ZeroAdd(orderInfo.getLeftPrincipal(), planInfo.getLeftPrincipal()));
                orderInfo.setLeftFee(AmountUtil.null2ZeroAdd(orderInfo.getLeftFee(), planInfo.getLeftFee()));
                orderInfo.setLeftWarrantyFee(AmountUtil.null2ZeroAdd(orderInfo.getLeftWarrantyFee(), planInfo.getLeftWarrantyFee()));
                orderInfo.setLeftEarlySettleFee(AmountUtil.null2ZeroAdd(orderInfo.getLeftEarlySettleFee(), planInfo.getLeftEarlySettleFee()));
                orderInfo.setLeftLateFee(AmountUtil.null2ZeroAdd(orderInfo.getLeftLateFee(), planInfo.getLeftLateFee()));
                orderInfo.setLeftPentyFee(AmountUtil.null2ZeroAdd(orderInfo.getLeftPentyFee(), planInfo.getLeftPentyFee()));
                orderInfo.setLeftCompFee(AmountUtil.null2ZeroAdd(orderInfo.getLeftCompFee(), planInfo.getLeftCompFee()));
                orderInfo.setLeftAmcFee(AmountUtil.null2ZeroAdd(orderInfo.getLeftAmcFee(), planInfo.getLeftAmcFee()));
                orderInfo.setTotalLeftAmount(AmountUtil.null2ZeroAdd(orderInfo.getTotalLeftAmount(), planInfo.getTotalLeftAmount()));

            }
            orderInfo.setPlanInfoList(planInfoList);
            orderInfo.setOrderOverDueStage(ordersInfo.getExceedStatus());
            orderInfoList.add(orderInfo);
        }
        if(CollectionUtils.isNotEmpty(orderInfoList)){
            orderInfoList.sort(Comparator.comparing(ManualDeductionTrailResp.OrderInfo::getOrderNo));
        }
        trailResp.setOrderInfoList(orderInfoList);
        trailResp.setDeductAmount(leftTotalAmount);
        trailResp.setLeftTotalAmount(leftTotalAmount);
        trailResp.setLeftPrincipal(leftPrincipal);
        trailResp.setLeftFee(leftFee);
        trailResp.setLeftWarrantyFee(leftWarrantyFee);
        trailResp.setLeftEarlySettleFee(leftEarlySettleFee);
        trailResp.setLeftLateFee(leftLateFee);
        trailResp.setLeftPentyFee(leftPentyFee);
        trailResp.setLeftCompFee(leftCompFee);
        trailResp.setLeftAmcFee(leftAmcFee);
        List<ManualDeductionTrailResp.CardVo> cardVos = convertCardVo(manualDeductCommonService.retainListAll(orderSupportCardMap), orderDefaultCardMap);
        trailResp.setCardVoList(cardVos);
        trailResp.setOperatorGroup(manualDeductCommonService.getUserOrg(ReqTypeEnum.MANUAL_DEDUCT));

        String canPartDeduct = canPartDeduct(manualDeductContext, trailMap, orderInfoList);

        trailResp.setCanPartDeduct(canPartDeduct);
        // 特殊处理：订单渠道 = 甜橙金融，扣款卡号可以为空
        trailResp.setCardNumberBeEmpty(Constants.TCJR.equals(channel) ? Constants.Y : Constants.N);

        // 设置最小扣款金额
        trailResp.setMinDeductAmount(manualDeductCommonService.getManualDeductAmount(manualDeductContext.getOperator()));

        manualDeductContext.setTrailResp(trailResp);
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductResultProcess;
    }

    /**
     * 查询资产标签
     *
     * @param orderNo 订单号
     * @param assetId 资产ID
     * @return 资产标签映射，key为期数，value为标签信息
     */
    private Map<Integer, AssetLabelDTO> queryObtainTag(String orderNo, String assetId){
        return manualDeductCommonService.queryObtainTag(orderNo, assetId);

    }

    /**
     * 构建计划信息
     *
     * @param item 试算计划信息
     * @param planInfoMap 计划信息映射
     * @param labelMap 资产标签映射
     * @return 计划信息响应对象
     */
    private ManualDeductionTrailResp.PlanInfo buildPlanInfo(TrailPlanInfoBo item, Map<String, OrdersInfo.PlanInfo> planInfoMap, Map<Integer, AssetLabelDTO> labelMap){
        ManualDeductionTrailResp.PlanInfo planInfo = new ManualDeductionTrailResp.PlanInfo();
        OrdersInfo.PlanInfo planIn = planInfoMap.get(item.getStagePlanNo());

        planInfo.setStagePlanNo(item.getStagePlanNo());
        planInfo.setPmtDueDate(planIn.getRepaymentDate());
        planInfo.setStageNo(planIn.getStageNo());
        planInfo.setPlanOverDueStage(planIn.getExceedStatus());
        AssetLabelDTO assetLabelDTO = labelMap.get(planIn.getStageNo());
        String assetLabel = (assetLabelDTO != null && StringUtils.isNotBlank(assetLabelDTO.getObtainedLabel())) ?
                TagTypeEnum.valueOf(assetLabelDTO.getObtainedLabel()).getDesc() : null;
        planInfo.setObtainTag(assetLabel);
        planInfo.setLeftPrincipal(AmountUtil.null2Zero(item.getLeftPrincipal()));
        planInfo.setLeftFee(AmountUtil.null2Zero(item.getLeftFee()));
        planInfo.setLeftWarrantyFee(AmountUtil.null2Zero(item.getLeftWarrantyFee()));
        planInfo.setLeftEarlySettleFee(AmountUtil.null2Zero(item.getLeftEarlySettleFee()));
        planInfo.setLeftLateFee(AmountUtil.null2Zero(item.getLeftLateFee()));
        planInfo.setLeftPentyFee(AmountUtil.null2Zero(item.getLeftPentyFee()));
        planInfo.setLeftCompFee(AmountUtil.null2Zero(item.getLeftCompFee()));
        planInfo.setLeftAmcFee(AmountUtil.null2Zero(item.getLeftAmcFee()));
        planInfo.setTotalLeftAmount(AmountUtil.null2Zero(item.getTrailLeftAmount()));
        return planInfo;
    }

    /**
     * 卡列表信息转换
     *
     * @param cardBos 卡信息列表
     * @param orderDefaultCardMap 默认卡列表映射
     * @return 卡信息响应对象列表
     */
    private List<ManualDeductionTrailResp.CardVo> convertCardVo(List<CardBo> cardBos, Map<String, DefaultCardBo> orderDefaultCardMap){
        log.debug("cardBos = {}, 默认卡列表 = {}", JSON.toJSONString(cardBos),
                JSON.toJSONString(orderDefaultCardMap));
        if(CollectionUtils.isEmpty(cardBos)){
            return new ArrayList<>();
        }
        // 默认卡
        String defaultCardId = "";
        for (Map.Entry<String, DefaultCardBo> entry: orderDefaultCardMap.entrySet()) {
            if(entry.getValue() != null){
                defaultCardId = entry.getValue().getCardId();
            }
        }
        String finalDefaultCardId = defaultCardId;
        return cardBos.stream().map(item ->{
            boolean b = StringUtils.isNotBlank(item.getCardId()) && finalDefaultCardId.equals(item.getCardId());
            ManualDeductionTrailResp.CardVo cardVo = new ManualDeductionTrailResp.CardVo();
            cardVo.setCardId(item.getCardId());
            cardVo.setCardNo(item.getCardNo());
            cardVo.setDefaultDebitCard(b || item.isDefault());
            return cardVo;
        }).collect(Collectors.toList());

    }


    /**
     * 试算订单是否可以部分还款
     *
     * @param manualDeductContext 手动扣款上下文
     * @param trailMap 试算计划信息映射，key为订单号
     * @param orderInfoList 订单信息列表
     * @return Y-支持部分还款，N-不支持部分还款
     */
    private String canPartDeduct(ManualDeductContext manualDeductContext,
                                 Map<String, List<TrailPlanInfoBo>>  trailMap,
                                 List<ManualDeductionTrailResp.OrderInfo> orderInfoList){
        boolean isOverdue = DeductTagEnum.O.name().equals(manualDeductContext.getTrailReq().getDeductTag());
        // 打包部分还款场景（逾期，且包含未到期分期），默认不支持部分还款
        for (ManualDeductionTrailResp.OrderInfo orderInfo: orderInfoList) {
            List<ManualDeductionTrailResp.PlanInfo> planInfoList = orderInfo.getPlanInfoList();
            Optional<Date> first = planInfoList.stream().map(ManualDeductionTrailResp.PlanInfo::getPmtDueDate)
                    .filter(repayDate -> DateUtil.compareDate(repayDate, new Date()) > 0).findFirst();
            if(first.isPresent() && isOverdue){
                log.debug("是逾期查询，且包含未到期分期，默认不支持部分还款");
                return cn.sunline.common.enums.Indicator.N.name();
            }
        }
        return  isOverdue ? (tryCanPartDeduct(manualDeductContext, trailMap)? cn.sunline.common.enums.Indicator.Y.name(): cn.sunline.common.enums.Indicator.N.name())
                : cn.sunline.common.enums.Indicator.N.name();
    }

    /**
     * 查询是否支持部分还款
     *
     * @param manualDeductContext 手动扣款上下文
     * @param trailMap 试算计划信息映射，key为订单号
     * @return true-支持部分还款，false-不支持部分还款
     */
    private boolean tryCanPartDeduct(ManualDeductContext manualDeductContext, Map<String, List<TrailPlanInfoBo>>  trailMap){
        boolean canPartDeduct = true;
        Map<String, OrdersInfo> ordersInfoMap = manualDeductContext.getOrdersInfoMap();
        Map<String, OrdersInfo.PlanInfo> planInfoMap = manualDeductContext.getPlanInfoMap();

        List<RepayOrderVo> repayOrderVoList = new ArrayList<>();
        trailMap.forEach((k,v) ->{
            RepayOrderVo vo = new RepayOrderVo();
            vo.setOrderNo(k);
            vo.setUid(ordersInfoMap.get(k).getUid());
            vo.setAssetId(ordersInfoMap.get(k).getAssetId());
            vo.setBank(ordersInfoMap.get(k).getBank());
            List<StagePlanVo> stagePlanVos = v.stream().map(it -> {
                StagePlanVo planVo = new StagePlanVo();
                planVo.setPlanNo(it.getStagePlanNo());
                planVo.setStageNo(planInfoMap.get(it.getStagePlanNo()).getStageNo());
                // 实还
                planVo.setRepayAmount(it.getTotalLeftAmount()!= null? (int) Math.floor(it.getTrailLeftAmount()/2): 0);
                planVo.setLeftAmount(it.getTotalLeftAmount()); //试算返回的剩余应还
                // 担保费
                planVo.setWarrantyFee(it.getLeftWarrantyFee());
                // 内部担保费
                planVo.setWarrantyFeeIn(it.getInLeftWarrantyFee());
                // 外部担保费
                planVo.setWarrantyFeeOut(it.getOutLeftWarrantyFee());
                // 提前结清手续费
                planVo.setEarlySettleFee(it.getLeftEarlySettleFee());
                // 本金
                planVo.setPrincipal(it.getLeftPrincipal());
                // 剩余本金
                planVo.setLeftPrincipalAfterRepay(it.getLeftPrincipalAfterRepay());
                return planVo;
            }).collect(Collectors.toList());
            vo.setStagePlanVos(stagePlanVos);
            repayOrderVoList.add(vo);
        });
        try {
            log.debug("manualDeductResultProcess, 试算判断是否支持部分还款调用repayCheckV2, 请求参数 = {}", JSON.toJSONString(repayOrderVoList));
            checkCommonService.callRepayFront(RepayWay.MANUAL_DEDUCT,repayOrderVoList);
        }catch (Exception e){
            log.debug("check partial deduct failed", e);
            canPartDeduct = false;
        }

        return canPartDeduct;

    }

}
