package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.RepayListsReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.payment.PaymentService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.repay.FundDeductionRecordService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_NEED_PAYMENT_DEDUCT;
import static cn.caijiajia.fundcore.enums.YesNoEnum.NO;
import static cn.caijiajia.fundcore.enums.YesNoEnum.YES;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.ASSET_ID;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.BANK;
/**
 * @author huchen
 */
@Slf4j
@Service
public class FundStandardRepayListEntranceProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private FundDeductionRecordService fundDeductionRecordService;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        // 组装RepayTransBo
        RepayListsReq req = repayListTransBo.getRepayListsReq();
        buildRepayTransBo(repayListTransBo,req);
        repayListTransBo.setDataJson(new JSONObject());
        Optional.ofNullable(req.getRepayTypeEnum())
                .ifPresent(repayTypeEnum
                        -> repayListTransBo.getDataJson().put("isOffRepay", RepayTypeEnum.OFFLINE.equals(repayTypeEnum)));
        Map<String, Object> factsMap = new HashMap<>(8);
        factsMap.put(BANK, repayListTransBo.getBank());
        factsMap.put(ASSET_ID, repayListTransBo.getAssetId());
        // 以下两个输入项，组成一个还款前
        factsMap.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.REPAY);
        factsMap.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
        // 还款方式：线上or线下
        factsMap.put(DecisionInputConstant.FACT_REPAY_TYPE, req.getRepayTypeEnum());
        processContext.addFacts(factsMap);
        Map<String, Object> darkCheckExtInfoMap = new HashMap<>(8);
        darkCheckExtInfoMap.put("uid", repayListTransBo.getUid());
        repayListTransBo.setDarkCheckExtInfoMap(darkCheckExtInfoMap);

        // todo 小贷切扣
        boolean needPaymentDeduct = paymentService.needPaymentDeduct(repayListTransBo.getBank(),
                repayListTransBo.getAssetId(), repayListTransBo.getTransType(), req.getUid());
        // 还款是否走payment扣款
        processContext.getFacts().put(FACT_NEED_PAYMENT_DEDUCT, needPaymentDeduct ? YES.name() : NO.name());

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    private void buildRepayTransBo(RepayListTransBo repayListTransBo,RepayListsReq repayListsReq) {
        List<RepayTransBo> repayTransBos = new LinkedList<>();
        String bank = repayListTransBo.getBank();
        String uid = repayListTransBo.getUid();
        String cardNo = repayListTransBo.getRepayListsReq().getCardNo();

        Map<String, List<RepayListsReq.StagePlanBo>> stagePlanListsMap = repayListTransBo.getStagePlanListsMap();
        stagePlanListsMap.forEach((orderNo, value) -> {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            String bizSerial = repayListTransBo.getBizSerial() + "_" + orderNo;
            // todo 是否有需要构建每个repayTransBo。在构建之前要先判断还款订单数量不能大于多少。
            RepayTransBo repayTransBo = RepayTransBo.builder().orderNo(orderNo).bank(bank).uid(uid).bizSerial(bizSerial)
                    .transType(repayListTransBo.getTransType())
                    .stageNoList(value.stream().map(RepayListsReq.StagePlanBo::getStage).collect(Collectors.toList()))
                    .stagePlans(getStagePlanByStagePlanBo(value))
                    .assetId(repayListTransBo.getAssetId())
                    .loanNo(order.getLoanReceiptNo())
                    //放款申请号（资方的外部订单号）
                    .requestNo(order.getTransSerial())
                    .repayReq(RepayReq.builder().bizSerial(bizSerial).bank(bank)
                            .cardNo(cardNo).repayTotal(getRepayListActualAmount(value)).uid(uid).orderNo(orderNo)
                            .stagePlans(buildRepayPlanBo(value))
                            .repayTypeEnum(repayListTransBo.getRepayListsReq().getRepayTypeEnum())
                            .ext(repayListsReq.getExt())
                            .build())
                    .build();
            repayTransBos.add(repayTransBo);

            // 保存资方扣款记录
            fundDeductionRecordService.saveFundDeductionRecordFormRepay(repayTransBo);
        });
        repayListTransBo.setRepayTransBoList(repayTransBos);

    }

    private int getRepayListActualAmount(List<RepayListsReq.StagePlanBo> stagePlanBos) {
        int sum = 0;
        if (CollectionUtils.isNotEmpty(stagePlanBos)){
            for (RepayListsReq.StagePlanBo s : stagePlanBos) {
                sum += s.getRepayTotal();
            }
        }
        return sum;
    }

    private List<RepayReq.StagePlanBo> buildRepayPlanBo(List<RepayListsReq.StagePlanBo> stagePlanBos) {
        List<RepayReq.StagePlanBo> stagePlanBoLists = new LinkedList<>();
        stagePlanBos.forEach(stagePlanBo -> {
            RepayReq.StagePlanBo builder = RepayReq.StagePlanBo.builder().stageOrderNo(stagePlanBo.getStageOrderNo()).stage(stagePlanBo.getStage())
                    .totalStage(stagePlanBo.getTotalStage()).principal(stagePlanBo.getPrincipal())
                    .interest(stagePlanBo.getInterest()).fee(stagePlanBo.getWarrantyFee())
                    .totalAmount(stagePlanBo.getTotalAmount()).build();
            stagePlanBoLists.add(builder);
        });
        return stagePlanBoLists;
    }

    public List<StagePlan> getStagePlanByStagePlanBo(List<RepayListsReq.StagePlanBo> stagePlanBos){
        if (CollectionUtils.isNotEmpty(stagePlanBos)){
            String stageOrderNo = stagePlanBos.get(0).getStageOrderNo();
            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                    .andStageNoIn(stagePlanBos.stream().map(RepayListsReq.StagePlanBo::getStage).collect(Collectors.toList()));
            return stagePlanService.getStagePlanByExample(stagePlanExample);
        }
        return new ArrayList<>();
    }


}
