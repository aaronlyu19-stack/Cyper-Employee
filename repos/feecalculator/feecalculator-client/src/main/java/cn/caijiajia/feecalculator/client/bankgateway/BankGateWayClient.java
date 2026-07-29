package cn.caijiajia.feecalculator.client.bankgateway;

import cn.caijiajia.bankgateway.common.bo.AmountComponentBo;
import cn.caijiajia.bankgateway.common.bo.TrialStagePlanInfo;
import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.req.GetLightAssetRateReq;
import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bankgateway.common.resp.GetLightAssetRateResp;
import cn.caijiajia.bankgateway.common.resp.StageOrderTrialResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.preconditions.CjjClientPreconditions;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zx
 * @desc bankgateway feign 调用
 * @date 2019-11-06 16:17
 */
@Slf4j
@Service
public class BankGateWayClient {

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    /**
     * 转换轻资产计划
     * @param stagePlanInfoList 资金试算结果
     * @return 标准轻资产计划
     */
    public static List<TrialPlanLightAssetDetail> transferLightTrialPlan(List<TrialStagePlanInfo> stagePlanInfoList) {
        CjjClientPreconditions.notEmpty(stagePlanInfoList);
        return stagePlanInfoList.stream().map(stagePlanInfo ->{
            TrialPlanLightAssetDetail trialPlan = TrialPlanLightAssetDetail.builder()
                        .stageNo(stagePlanInfo.getStage())
                        .principal(stagePlanInfo.getPrincipal())
                        .interest(stagePlanInfo.getInterest())
                        .repaymentDate(stagePlanInfo.getRepayDate())
                    .build();
            buildExtComponents(stagePlanInfo.getComponentList(), trialPlan);
            return trialPlan;
        }).collect(Collectors.toList());
    }

    /**
     * // 构建轻资产资账扩展成分
     */
    private static void buildExtComponents(List<AmountComponentBo> amountComponentBos, TrialPlanLightAssetDetail trialPlan) {
        if (CollectionUtils.isEmpty(amountComponentBos)) {
            return;
        }
        amountComponentBos.forEach(amountComponentBo -> {
            if (ComponentsEnum.WARRANTY_FEE.toString().equals(amountComponentBo.getType())) {
                trialPlan.setWarrantyFee(amountComponentBo.getAmount());
            }
            if (ComponentsEnum.MERCHANT_FEE.toString().equals(amountComponentBo.getType())) {
                trialPlan.setMerchantFee(amountComponentBo.getAmount());
            }
            if (ComponentsEnum.AMC_FEE.toString().equals(amountComponentBo.getType())) {
                trialPlan.setAmcFee(amountComponentBo.getAmount());
            }

        });
    }


    /**
     * 调用bankGateway feignClient
     * @param lendTrialReq
     * @return
     */
    public StageOrderTrialResp queryStageOrderTrialInfo(LendTrialReq lendTrialReq){
        StageOrderTrialReq stageOrderTrialReq = buildStageOrderTrialReq(lendTrialReq);
        return bankGatewayProxyService.queryStageOrderTrialInfo(stageOrderTrialReq);
    }

    /**
     * 调用bankGateway feignClient
     * @param stageOrderTrialReq
     * @return
     */
    public StageOrderTrialResp queryStageOrderTrialInfo(StageOrderTrialReq stageOrderTrialReq){
        return bankGatewayProxyService.queryStageOrderTrialInfo(stageOrderTrialReq);
    }

    /**
     * 调用bankGateway feignClient
     * @param loanTrialBo
     * @return
     */
    public List<BankStagePlan> queryStageOrderTrialInfo(LoanTrialBo loanTrialBo){
        StageOrderTrialReq stageOrderTrialReq = StageOrderTrialReq.builder()
                .amount(loanTrialBo.getPrincipal())
                .assetId(loanTrialBo.getAssetId())
                .bank(loanTrialBo.getBank())
                .businessType(loanTrialBo.getBusinessType())
                .uid(loanTrialBo.getUid())
                .loanRate(loanTrialBo.getAnnualFeeRate())
                .discountRate(loanTrialBo.getCalcAnnualFeeRate())
                .stage(loanTrialBo.getTotalStage())
                .build();
        StageOrderTrialResp stageOrderTrialResp = bankGatewayProxyService.queryStageOrderTrialInfo(stageOrderTrialReq);

        List<StageOrderTrialResp.StagePlan> stagePlans = stageOrderTrialResp.getStagePlans();
        return transferBankStagePlans(stagePlans);
    }

    public static List<BankStagePlan> transferBankStagePlans(List<StageOrderTrialResp.StagePlan> stagePlans) {
        stagePlans.sort(Comparator.comparing(StageOrderTrialResp.StagePlan::getRepayDate));
        List<BankStagePlan> bankStagePlans = Lists.newArrayList();
        int stageNo = 1;
        for (StageOrderTrialResp.StagePlan stagePlan : stagePlans) {
            BankStagePlan calcTrialPlan = new BankStagePlan();
            calcTrialPlan.setPrincipal(stagePlan.getPrincipal());
            calcTrialPlan.setInterest(stagePlan.getInterest());
            calcTrialPlan.setRepaymentDate(DateUtil.conver2Date(stagePlan.getRepayDate()));
            calcTrialPlan.setStageNo(stageNo++);
            List<AmountComponentBo> componentBos = stagePlan.getComponents();
            if (CollectionUtils.isNotEmpty(componentBos)) {
                componentBos.forEach(amountComponentBo -> {
                    if(ComponentsEnum.WARRANTY_FEE.toString().equals(amountComponentBo.getType())) {
                        calcTrialPlan.setWarrantyFee(amountComponentBo.getAmount());
                    }
                });
            }
            bankStagePlans.add(calcTrialPlan);
        }
        return bankStagePlans;
    }

    public static List<TrialPlanLightAssetDetail> transferTrialPlanLightAssetDetails(List<StageOrderTrialResp.StagePlan> stagePlans) {
        stagePlans.sort(Comparator.comparing(StageOrderTrialResp.StagePlan::getRepayDate));
        List<TrialPlanLightAssetDetail> trialPlanLightAssetDetails = Lists.newArrayList();
        int stageNo = 1;
        for (StageOrderTrialResp.StagePlan stagePlan : stagePlans) {
            TrialPlanLightAssetDetail trialPlanLightAssetDetail = TrialPlanLightAssetDetail.builder()
                    .principal(stagePlan.getPrincipal())
                    .interest(stagePlan.getInterest())
                    .repaymentDate(DateUtil.conver2Date(stagePlan.getRepayDate()))
                    .stageNo(stageNo++)
                    .build();
            List<AmountComponentBo> componentBos = stagePlan.getComponents();
            if (CollectionUtils.isNotEmpty(componentBos)) {
                buildExtComponents(componentBos, trialPlanLightAssetDetail);
            }
            trialPlanLightAssetDetails.add(trialPlanLightAssetDetail);
        }
        return trialPlanLightAssetDetails;
    }

    private StageOrderTrialReq buildStageOrderTrialReq(LendTrialReq lendTrialReq) {
        return StageOrderTrialReq.builder()
                .uid(lendTrialReq.getUid())
                .bank(lendTrialReq.getBank())
                .amount(lendTrialReq.getPrincipal())
                .businessType(lendTrialReq.getBusinessType())
                .stage(lendTrialReq.getTotalStage())
                .assetId(lendTrialReq.getAssetId())
                .loanRate(ObjectUtils.defaultIfNull(lendTrialReq.getOriginalFeeRate(), lendTrialReq.getAnnualFeeRate()))
                .discountRate(lendTrialReq.getAnnualFeeRate())
                .build();
    }

    /**
     * 调用资金还款试算
     * @return 资方应收总金额
     */
    public Integer repayTrial(String orderNo, BankEnum bank) {
        try {
            return bankGatewayProxyService.getRepayTrial(orderNo, bank);
        } catch (HttpClientException var3) {
            log.warn("调用 bg getRepayTrial 接口超时:orderNo = " + orderNo + ", var3 =" + var3);
            throw var3;
        } catch (Exception var4) {
            log.warn("调用 bg getRepayTrial 接口超时:orderNo = " + orderNo + ", var4 =" + var4);
            throw var4;
        }
    }

    public GetLightAssetRateResp getLightAssetRate(GetLightAssetRateReq lightAssetRateReq) {
        return bankGatewayProxyService.getLightAssetRate(lightAssetRateReq.getBank(), lightAssetRateReq);
    }

    /**
     * 资方还款试算，通用试算接口，会返回完整的试算结果「不再依赖于feeCalculator的试算数据」
     * 注：目前用于:大地保险、中原分润、海尔分润
     */
    public CommonRepayTrialResp commonTrial(CommonRepayTrialReq req) {
        try {
            CommonRepayTrialResp resp = bankGatewayProxyService.commonRepayTrial(req);
            if (resp == null) {
                throw new CjjClientException(ErrorCode.ERR_CALL_LEND_TRIAL.getCode(), JSON.toJSONString(req));
            }
            return resp;
        } catch (Exception e) {
            log.warn("调用 bg commonRepayTrial 接口失败:orderNo = " + req.getOrderNo() + ", e =" + e);
            throw e;
        }
    }


}
