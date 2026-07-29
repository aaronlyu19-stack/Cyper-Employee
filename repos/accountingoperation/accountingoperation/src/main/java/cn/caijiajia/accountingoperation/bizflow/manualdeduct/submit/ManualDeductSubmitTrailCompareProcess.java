package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.service.CheckCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description: 试算结果比对
 * @author: moruihai
 * @create: 2021-08-03 11:05
 **/

@Service("manualDeductSubmitTrailCompareProcess")
@Slf4j
public class ManualDeductSubmitTrailCompareProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Autowired
    private CheckCommonService checkCommonService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        List<TrailPlanInfoBo> trailPlanInfoBos = manualDeductContext.getTrailPlanInfoBos();

        Integer totalLeftAmount = 0;
        Integer totalTrailLeftAmont = 0;
        if(CollectionUtils.isNotEmpty(trailPlanInfoBos)){
            totalLeftAmount = trailPlanInfoBos.stream().mapToInt(TrailPlanInfoBo::getTotalLeftAmount).sum();
            totalTrailLeftAmont = trailPlanInfoBos.stream().mapToInt(TrailPlanInfoBo::getTrailLeftAmount).sum();
        }
        boolean partDeduct = false;
        if(DeductTagEnum.O.name().equals(manualDeductContext.getSubmitReq().getDeductTag())){
            if (totalLeftAmount.intValue() < manualDeductContext.getSubmitReq().getDeductAmount().intValue()) {
                log.info("两次试算金额,{},{}",totalLeftAmount, manualDeductContext.getSubmitReq().getDeductAmount());
                throw new CjjClientException(12001, "提交金额超过剩余未还，请核对");
            }
            if (totalTrailLeftAmont.intValue() != manualDeductContext.getSubmitReq().getDeductAmount().intValue()) {
                log.info("两次试算金额,{},{}",totalTrailLeftAmont, manualDeductContext.getSubmitReq().getDeductAmount());
                throw new CjjClientException(12001, "提交和试算金额不一致，请核对");
            }
            submitCallRepayFront(manualDeductContext, DeductTagEnum.O);
            if(totalLeftAmount.intValue() > manualDeductContext.getSubmitReq().getDeductAmount().intValue()){
                partDeduct = true;
            }
            manualDeductContext.setPartRepay(partDeduct);
            manualDeductContext.setContinueDeduct(Indicator.N.name());
        }
        if(DeductTagEnum.A.name().equals(manualDeductContext.getSubmitReq().getDeductTag())){
            if (totalTrailLeftAmont.intValue() != manualDeductContext.getSubmitReq().getDeductAmount().intValue()) {
                log.info("两次试算金额,{},{}",totalLeftAmount, manualDeductContext.getSubmitReq().getDeductAmount());
                throw new CjjClientException(12001, "两次试算金额不一致，请核对");
            }
            manualDeductContext.setPartRepay(partDeduct);
            submitCallRepayFront(manualDeductContext, DeductTagEnum.A);
        }
        return createSuccessProcessFlag(processContext,"trailResultCheck",Indicator.Y.name());
    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitTrailCompareProcess;
    }

    private void submitCallRepayFront(ManualDeductContext manualDeductContext, DeductTagEnum deductTagEnum){
        boolean skipCheckRepayfront = checkCommonService.skipCheckRepayfront(manualDeductContext.getOrdersInfoList(), manualDeductContext.getSplitFactBo(), RepayWay.MANUAL_DEDUCT);
        if (skipCheckRepayfront) {
            log.info("跳过调用账务检验 bizserial[{}]", manualDeductContext.getDeductNo());
            return;
        }
        Map<String, OrdersInfo> ordersInfoMap = manualDeductContext.getOrdersInfoMap();
        Map<String, OrdersInfo.PlanInfo> planInfoMap = manualDeductContext.getPlanInfoMap();
        List<TrailPlanInfoBo> trailPlanInfoBos = manualDeductContext.getTrailPlanInfoBos();
        Map<String,List<TrailPlanInfoBo>> trailPlanMap = trailPlanInfoBos.stream().collect(Collectors.groupingBy(TrailPlanInfoBo::getOrderNo));

        List<RepayOrderVo> repayOrderVoList = new ArrayList<>();
        trailPlanMap.forEach((k,v) ->{
            RepayOrderVo vo = new RepayOrderVo();
            vo.setOrderNo(k);
            vo.setUid(ordersInfoMap.get(k).getUid());
            vo.setAssetId(ordersInfoMap.get(k).getAssetId());
            vo.setBank(ordersInfoMap.get(k).getBank());
            List<StagePlanVo> stagePlanVos = v.stream().map(it -> {
                StagePlanVo planVo = new StagePlanVo();
                planVo.setPlanNo(it.getStagePlanNo());
                planVo.setStageNo(planInfoMap.get(it.getStagePlanNo()).getStageNo());
                if(DeductTagEnum.O.equals(deductTagEnum)){
                    planVo.setRepayAmount(it.getTrailLeftAmount()); //实还
                    planVo.setLeftAmount(it.getTotalLeftAmount()); //试算的应还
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
                }
                return planVo;
            }).collect(Collectors.toList());
            vo.setStagePlanVos(stagePlanVos);
            repayOrderVoList.add(vo);
        });
        log.info("manualDeductSubmitTrailCompareProcess, 扣款提交调用repayCheckV2, 请求参数 = {}", JSON.toJSONString(repayOrderVoList));
        checkCommonService.callRepayFront(RepayWay.MANUAL_DEDUCT,repayOrderVoList);
    }
}
