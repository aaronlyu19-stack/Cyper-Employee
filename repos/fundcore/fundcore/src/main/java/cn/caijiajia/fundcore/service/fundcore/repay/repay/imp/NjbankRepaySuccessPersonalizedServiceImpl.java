package cn.caijiajia.fundcore.service.fundcore.repay.repay.imp;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.repay.IFundStandardRepaySuccessPersonalizedService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * @author liuchenglong
 * @date 2022/07/07/11:42
 */
@Slf4j
@Service
@SupportBank(BankEnum.NJBANK)
public class NjbankRepaySuccessPersonalizedServiceImpl implements IFundStandardRepaySuccessPersonalizedService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private DefaultRepaySuccessPersonalizedServiceImpl personalizedService;

    private static List<String> COMPONENT_LIST = Lists.newArrayList(ComponentsEnum.PRINCIPAL.name(),
            ComponentsEnum.FEE.name(),
            ComponentsEnum.INTEREST.name(),
            ComponentsEnum.AMOUNT.name());

    @Override
    public String assembleExtraParam(String bizSerial, StagePlan stagePlan,
                                     Integer repayTotal, BigDecimal subtractAmount,
                                     StagePlanStatusEnum stagePlanStatusEnum,
                                     RepayTransBo repayTransBo) {
        if (isOnline(repayTransBo)) {
            return personalizedService.assembleExtraParam(bizSerial, stagePlan, repayTotal, subtractAmount, stagePlanStatusEnum, repayTransBo);
        }

        String assetId = repayTransBo.getAssetId();

        if (!AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(assetId) && !repayTransBo.getSettle()) {
            return "";
        }

        // 南京银行随借随还，由于资方提前结清结清后，再查询还款计划不返回，所以需要拿实结 的值 【覆盖】作为应值
        RepayResult repayResult = repayTransBo.getRepayResult();
        if (Objects.isNull(repayResult)) {
            log.info("南京银行灵活还款提前结清设置拓展参数失败，还款结果数据为空，bizSerial:{}", bizSerial);
            return "";
        }

        Map<String, String> extraParam = repayResult.getRepayExts();
        if (MapUtils.isEmpty(extraParam)) {
            log.info("南京银行灵活还款提前结清设置拓展参数失败，还款实结数据为空，bizSerial:{}", bizSerial);
            return "";
        }

        // 查询分期历史累计已还
        List<StagePlan> stagePlans = stagePlanService.getStagePlansWithBlobs(repayTransBo.getOrderNo(), Lists.newArrayList(stagePlan.getStageNo()));
        if (CollectionUtils.isEmpty(stagePlans)) {
            log.info("南京银行灵活还款提前结清设置拓展参数失败，还款计划数据为空，bizSerial:{}", bizSerial);
            return "";
        }

        // 获取当期分期扩展参数，主要存放历史已还、应还成份
        StagePlan originStagePlan = stagePlans.get(0);
        RepayPlanStoreResult.RepayPlan plaExtraParam;
        if (Strings.isNullOrEmpty(originStagePlan.getExtraParam())) {
            plaExtraParam = RepayPlanStoreResult.RepayPlan.builder()
                    .components(new ArrayList<>())
                    .realComponents(new ArrayList<>())
                    .build();
        } else {
            plaExtraParam = JSONObject.parseObject(originStagePlan.getExtraParam(), RepayPlanStoreResult.RepayPlan.class);
        }

        Integer minStage = repayTransBo.getStageNoList().stream().min(Integer::compareTo).get();
        List<String> componentTypes = Lists.newArrayList(ComponentsEnum.PRINCIPAL.name(),
                ComponentsEnum.FEE.name(),
                ComponentsEnum.INTEREST.name(),
                ComponentsEnum.AMOUNT.name());

        // 提前结清应还成份  应还成份 = 本次入账金额 + 历史还款金额
        List<BankStagePlanBo.BalanceItem> dueBalanceItemList = new ArrayList<>();

        // 提前结清会缩期到最小期，把金额都设置到最小期
        if (stagePlan.getStageNo().equals(minStage)) {
            // 设置本次入账明细，保存到repayResult的amountDetails
            setIncomeDetail(repayTransBo, repayResult);
            // 当前实还
            List<PreRepayResp.AmountDetail> currentRealRepayComponents = Optional.ofNullable(repayResult.getAmountDetails()).orElseGet(ArrayList::new);
            // 历史累计已还
            List<BankStagePlanBo.BalanceItem> historyRealComponents = Optional.ofNullable(plaExtraParam.getRealComponents()).orElseGet(ArrayList::new);

            for (String component : componentTypes) {
                // 历史还款金额
                Integer amount = historyRealComponents.stream().filter(item -> item.getType().equals(component)).findFirst().map(BankStagePlanBo.BalanceItem::getAmount).orElse(0);

                currentRealRepayComponents.stream().filter(realPlanComponent -> realPlanComponent.getStage().equals(minStage)).forEach(amountDetail -> {
                    if (amountDetail.getRepayBalanceType().equals(component)) {
                        dueBalanceItemList.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component)
                                .amount(amountDetail.getAmount() + amount)
                                .build());
                    }
                });

                // 如果实还没有该成份，默认赋值为历史已还
                long count = dueBalanceItemList.stream().filter(item -> item.getType().equals(component)).count();
                if (count == 0) {
                    dueBalanceItemList.add(BankStagePlanBo.BalanceItem.builder()
                            .type(component)
                            .amount(amount)
                            .build());
                }
            }
        } else {
            for (String component : componentTypes) {
                if (extraParam.containsKey(component)) {
                    dueBalanceItemList.add(BankStagePlanBo.BalanceItem.builder()
                            .type(component)
                            .amount(0)
                            .build());
                }
            }
        }

        String result = JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                .components(dueBalanceItemList)
                .realComponents(plaExtraParam.getRealComponents())
                .build());
        log.info("南京银行灵活还款提前结清设置拓展参数,bizSerial:{}, 分期计划{}, 扩展参数{}", bizSerial, JSON.toJSONString(stagePlan), result);
        // 提前结清 实还不累加到realComponents
        return result;
    }

    private void setIncomeDetail(RepayTransBo repayTransBo, RepayResult repayResult) {

        if (repayResult.getRepayExts() == null) {
            return;
        }

        Map<String, String> exts = repayResult.getRepayExts();
        List<PreRepayResp.AmountDetail> components = Lists.newArrayList();

        Integer minStage = repayTransBo.getStageNoList().stream().min(Integer::compareTo).get();
        COMPONENT_LIST.forEach(component -> {
            components.add(buildAmountDetail(minStage, component, exts));
        });

        // 未来期实还
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(repayTransBo.getOrderNo());

        stagePlans.stream().filter(stagePlan -> stagePlan.getStageNo() > minStage).forEach(stagePlan -> {
            COMPONENT_LIST.forEach(component -> {
                components.add(buildAmountDetail(stagePlan.getStageNo(), component, null));
            });
        });

        repayResult.setAmountDetails(components);
    }

    private PreRepayResp.AmountDetail buildAmountDetail(Integer stage, String repayBalanceType, Map<String, String> repayExt) {
        Integer amount = Optional.ofNullable(repayExt).map(ext -> new BigDecimal(ext.getOrDefault(repayBalanceType, "0")).intValue()).orElse(0);
        return PreRepayResp.AmountDetail.builder()
                .stage(stage)
                .repayBalanceType(repayBalanceType)
                .amount(amount)
                .build();
    }

    @Override
    public ProcessResult doAfterPaymentSuccess(RepayTransBo repayTransBo) {
        fundGatewayAdaptor.sendMsg(repayTransBo.getBank(),
                TransCodeEnum.DEDUCTION_APPLY,
                JSON.toJSONString(repayTransBo),
                RepayResult.class);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).isSaveProcessInfo(true).build();
    }


    private boolean isOnline(RepayTransBo repayTransBo) {
        JSONObject dataJson = repayTransBo.getDataJson();
        return !Optional.ofNullable(dataJson).map(v -> v.getBoolean("isOffRepay")).orElse(false);
    }

}
