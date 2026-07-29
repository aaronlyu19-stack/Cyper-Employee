package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description: 提交RE前处理
 * @author: moruihai
 * @create: 2021-08-03 11:09
 **/

@Service("manualDeductPreSubmitProcess")
@Slf4j
public class ManualDeductPreSubmitProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    private static final String GRAY_UPDATEPACKREPAY = "UpdatePackRepay";

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        RepayApplySubmitReq repayApplySubmitReq = buildRepayApply(manualDeductContext);
        manualDeductContext.setRepayApplySubmitReq(repayApplySubmitReq);
        manualDeductContext.setDeductExecNo(repayApplySubmitReq.getBizSerial());
        return createSuccessProcessResult();
    }


    /**
     * 组装扣款请求
     *
     * @param manualDeductContext
     * @return
     */
    private RepayApplySubmitReq buildRepayApply(ManualDeductContext manualDeductContext) {
        List<TrailOrderInfo> acutalOrderInfoList = manualDeductContext.getAcutalOrderInfoList();
        Map<String, OrdersInfo.PlanInfo> planInfoMap = manualDeductContext.getPlanInfoMap();

        List<TrailPlanInfoBo> trailPlanInfoBos = manualDeductContext.getTrailPlanInfoBos();
        Map<String, TrailPlanInfoBo> trailPlanInfoMap = new HashMap<>();
        trailPlanInfoBos.forEach(item -> {
            trailPlanInfoMap.put(item.getStagePlanNo(), item);
        });
        int repayAmount = 0;
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (TrailOrderInfo orderInfo : acutalOrderInfoList) {
            if(trailPlanInfoMap.get(orderInfo.getStagePlanNo()) == null){
                log.info("trailPlanInfoMap.get(orderInfo.getStagePlanNo()) = null, 跳过");
                continue;
            }
            RepayApplySubmitReq.StagePlanItem stagePlanItem = new RepayApplySubmitReq.StagePlanItem();
            stagePlanItem.setPayType(PayType.DEBIT_CARD);
            //试算实际要还的金额
            stagePlanItem.setAmount(trailPlanInfoMap.get(orderInfo.getStagePlanNo()).getTrailLeftAmount());
            stagePlanItem.setStageOrderNo(orderInfo.getOrderNo());
            stagePlanItem.setOrderNo(orderInfo.getOrderNo());
            stagePlanItem.setStagePlanNo(orderInfo.getStagePlanNo());
            stagePlanItem.setStageNo(planInfoMap.get(orderInfo.getStagePlanNo()).getStageNo());
            stagePlanItems.add(stagePlanItem);
            repayAmount += Optional.ofNullable(trailPlanInfoMap.get(orderInfo.getStagePlanNo()).getTrailLeftAmount()).orElse(0);
        }
        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        payItem.setPayType(PayType.DEBIT_CARD);
        payItem.setPayAmount(repayAmount);
        payItem.setPayInstrumentNo(manualDeductContext.getSubmitReq().getDeductCardId());

        List<RepayApplySubmitReq.PayItem> payItems = Lists.newArrayList();
        payItems.add(payItem);
        Map<String, String> extInfoMap = Maps.newHashMapWithExpectedSize(4);

        // 扩展字段增加扣款类型  全额扣款 or 部分扣款
        String value = manualDeductContext.getPartRepay() ? cn.caijiajia.accountingoperation.common.constants.Constants.MANUAL_PARTIAL_DEDUCT : cn.caijiajia.accountingoperation.common.constants.Constants.MANUAL_DEDUCT_ALL;
        extInfoMap.put(cn.caijiajia.accountingoperation.common.constants.Constants.MANUAL_DEDUCT_TYPE, value);
        String grayTag = BooleanUtils.isTrue(manualDeductContext.isGrayMutipleOrderDeduct()) ? GRAY_UPDATEPACKREPAY : null;
        RepayApplySubmitReq req = RepayApplySubmitReq.builder()
                .uid(manualDeductContext.getSubmitReq().getUid())
                .bizSerial(UUID.randomUUID().toString())
                .requestSource(Constants.SYSTEMNAME)
                .repayType(RepayType.BY_STAGE_PLAN)
                .repayWay(RepayWay.MANUAL_DEDUCT)
                .grayTag(grayTag)
                .sceneCode(manualDeductContext.getSceneCode())
                .repayAmount(repayAmount)
                .stagePlanItemList(stagePlanItems)
                .payItemList(payItems)
                .extInfoMap(extInfoMap)
                .build();
        manualDeductCommonService.enhanceSplitFact(req, manualDeductContext);
        return req;
    }


    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductOverDueTrailProcess;
    }


}
