package cn.caijiajia.repayengineapi.integration;

import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayStagePlan;
import cn.caijiajia.repayengineapi.integration.bo.*;
import cn.caijiajia.riskaccountengine.common.constant.EventTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableReq;
import cn.caijiajia.riskaccountengine.feignclient.LimitFeignClient;
import cn.caijiajia.riskaccountengine.sdk.NodeCodeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 额度系统
 * @description: 额度系统
 * @author: wuqingwu
 * @create: 2024/09/24 15:11
 */
@Slf4j
@Component
public class RiskActClientService {

    @Autowired
    private LimitFeignClient limitFeignClient;
    @Autowired
    private NodeCodeUtil nodeCodeUtil;
    @Autowired
    private GrayApiConfigs grayApiConfigs;


    /**
     * 额度调整
     * @param repayApply 申请单
     * @param repayIncomeDetailList 入账明细
     * @param repayOrderBoList 订单明细
     */
    public void adjustLimit(RepayApply repayApply, List<RepayIncomeDetail> repayIncomeDetailList, List<RepayOrderBo> repayOrderBoList){
        //获取业务类型by订单号分组
        Map<String, String> productCdByOrderNoMap = repayOrderBoList.stream().collect(Collectors.toMap(RepayOrderBo::getStageOrderNo, RepayOrderBo::getProductCd));
        //赋值业务类型
        repayIncomeDetailList.forEach(item -> item.setProductCd(productCdByOrderNoMap.get(item.getStageOrderNo())));
        //对入账明细按照业务类型分组
        Map<String, List<RepayIncomeDetail>> incomeDetailMapByProductCd = repayIncomeDetailList.stream().collect(Collectors.groupingBy(RepayIncomeDetail::getProductCd));
        //按照业务类型依次恢复额度
        incomeDetailMapByProductCd.forEach((productCd,incomeDetailList) -> {
            int amount = incomeDetailList.stream()
                    .map(RepayIncomeDetail::getPlanComponentInfoList)
                    .flatMap(Collection::stream)
                    .filter(item -> TermComponentType.PRINCIPAL == item.getComponentsEnum())
                    .mapToInt(item -> ObjectUtils.defaultIfNull(item.getRepayAmount(), 0)).sum();
            String deductBillNo = incomeDetailList.stream().findFirst().get().getDeductBillNo();
            UpdateAvailableReq updateAvailableReq = new UpdateAvailableReq();
            updateAvailableReq.setUid(repayApply.getUid());
            updateAvailableReq.setAmount(amount);
            updateAvailableReq.setEventType(EventTypeEnum.REPAY);
            updateAvailableReq.setNodeCode(nodeCodeUtil.listNodeCode(Lists.newArrayList(productCd)).get(0));
            updateAvailableReq.setTransSerial(productCd + deductBillNo);
            updateAvailableReq.setExtraBizNo(repayApply.getRepayApplyNo());

            limitFeignClient.repay(updateAvailableReq);
        });
    }

    /**
     * 额度调整
     * @param repayApply 申请单
     * @param incomeOrderDetails 入账明细
     * @param repayOrderBoList 订单明细
     */
    public void adjustRiskLimit(RepayApply repayApply, List<IncomeOrderDetail> incomeOrderDetails, List<RepayOrderBo> repayOrderBoList){
        //获取业务类型by订单号分组
        Map<String, String> productCdByOrderNoMap = repayOrderBoList.stream().collect(Collectors.toMap(RepayOrderBo::getStageOrderNo, RepayOrderBo::getProductCd));
        //赋值业务类型
        incomeOrderDetails.forEach(item -> item.setProductCd(productCdByOrderNoMap.get(item.getStageOrderNo())));
        //对入账明细按照业务类型分组
        Map<String, List<IncomeOrderDetail>> incomeDetailMapByProductCd = incomeOrderDetails.stream().collect(Collectors.groupingBy(IncomeOrderDetail::getProductCd));
        //按照业务类型依次恢复额度
        for (Map.Entry<String, List<IncomeOrderDetail>> entry : incomeDetailMapByProductCd.entrySet()) {
            String productCd = entry.getKey();
            List<IncomeOrderDetail> incomeDetailList = entry.getValue();
            int amount;
            //联合贷订单只恢复子订单中小贷的订单本金
            if(incomeDetailList.stream().anyMatch(item -> CommonConst.FLAG_Y.equals(item.getJointLoan()))){
                amount = incomeDetailList.stream()
                        .map(IncomeOrderDetail::getSubOrderDetailList)
                        .flatMap(Collection::stream)
                        .filter(item -> grayApiConfigs.getXdRepayengineOwnSubAssetIdList().contains(item.getSubAssetId()))
                        .mapToInt(item -> ObjectUtils.defaultIfNull(item.getRepayPrincipal(), 0))
                        .sum();
            } else {
                amount = incomeDetailList.stream()
                        .map(IncomeOrderDetail::getPlanDetailList)
                        .flatMap(Collection::stream)
                        .map(IncomePlanDetail::getPlanComponentInfoList)
                        .flatMap(Collection::stream)
                        .filter(item -> TermComponentType.PRINCIPAL == item.getComponentsEnum())
                        .mapToInt(item -> ObjectUtils.defaultIfNull(item.getRepayAmount(), 0)).sum();
            }
            if(amount <= 0){
                log.warn("待恢复额度为0,productCd:{},repayApplyNo:{}",productCd,repayApply.getRepayApplyNo());
                continue;
            }
            String deductBillNo = incomeDetailList.stream().findFirst().get().getDeductBillNo();
            UpdateAvailableReq updateAvailableReq = new UpdateAvailableReq();
            updateAvailableReq.setUid(repayApply.getUid());
            updateAvailableReq.setAmount(amount);
            updateAvailableReq.setEventType(EventTypeEnum.REPAY);
            updateAvailableReq.setNodeCode(nodeCodeUtil.listNodeCode(Lists.newArrayList(productCd)).get(0));
            updateAvailableReq.setTransSerial(productCd + deductBillNo);
            updateAvailableReq.setExtraBizNo(repayApply.getRepayApplyNo());

            limitFeignClient.repay(updateAvailableReq);
        }
    }

    /**
     * 同步流程恢复额度
     * @param stagePlans 订单明细
     * @param repayApply 还款对象
     */
    public void recoverLimit(List<RepayStagePlan> stagePlans, RepayApply repayApply) {
        //对入账明细按照业务类型分组
        Map<String, List<RepayStagePlan>> incomeDetailMapByProductCd = stagePlans.stream().collect(Collectors.groupingBy(RepayStagePlan::getProductCd));
        //按照业务类型依次恢复额度
        incomeDetailMapByProductCd.forEach((productCd,incomeDetailList) -> {
            int amount = incomeDetailList.stream()
                    .mapToInt(item -> ObjectUtils.defaultIfNull(item.getRepayPrincipal(), 0)).sum();
            UpdateAvailableReq updateAvailableReq = new UpdateAvailableReq();
            updateAvailableReq.setUid(repayApply.getUid());
            updateAvailableReq.setAmount(amount);
            updateAvailableReq.setEventType(EventTypeEnum.REPAY);
            updateAvailableReq.setNodeCode(nodeCodeUtil.getHeavyNodeCode(productCd,repayApply.getExtInfoMap().get(CommonConst.CHANNEL)));
            updateAvailableReq.setTransSerial(productCd + repayApply.getRepayApplyNo());
            updateAvailableReq.setExtraBizNo(repayApply.getRepayApplyNo());

            limitFeignClient.repay(updateAvailableReq);
        });

    }
}
