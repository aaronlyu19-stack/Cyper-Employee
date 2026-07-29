package cn.caijiajia.fundcore.service.fundcore.repay.pre.impl;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.RepayDimensionEnum;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.repay.RepayChannelTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayChannelCustomFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.pre.IPreRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 预还款处理类
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 10:36
 * @Version 1.0
 **/
@Slf4j
@Service
@Primary
public class CommonPreRepayService implements IPreRepayService {
    // 回购资方列表
    private static final List<String> CLAIM_BANKS = Lists.newArrayList(BankEnum.FUQICBHB.toString(), BankEnum.FUQICEB.toString()
            , BankEnum.YILLION.toString(),BankEnum.YLYXBANK.toString(), BankEnum.SRCBANK.toString());

    public static final String CLAIM_MARK = "1";

    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private RepayChannelCustomFactory repayChannelCustomFactory;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CommonRepayTrialService commonRepayTrialService;
    @Autowired
    private IRepayCheckServiceV2 repayCheckService;
    @Resource
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 预还款处理
     *
     * @param req
     * @return
     */
    @Override
    public PreRepayResp preRepayHandle(PreRepayReq req) {
        List<RepayReq.StagePlanBo> plans = req.getStagePlans();
        try {
            Boolean isClaim = false;
            if (CLAIM_BANKS.contains(req.getBank()) && !isPackageRepay(req)) {
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getStagePlans().get(0).getStageOrderNo());
                if (CLAIM_MARK.equals(stageOrder.getLoanOrg())) {
                    isClaim = true;
                } else if (null != configs
                        && null != configs.getClaimDays().get(req.getBank())) {
                    StagePlanCondition condition = StagePlanCondition.builder()
                            .stageOrderNo(req.getStagePlans().get(0).getStageOrderNo())
                            .hbStatus(StagePlanStatusEnum.LENDING.toString())
                            .repayDateLessOrEqual(DateTime.now().withTimeAtStartOfDay()
                                    .minusDays((Integer) configs.getClaimDays().get(req.getBank())).toDate())
                            .build();
                    isClaim = stagePlanService.countByCondition(condition) > 0;
                }
            }
            if (isClaim) {
                return PreRepayResp.builder()
                        .canSplit(true)
                        .channel(RepayChannelEnum.PAYMENT)
                        .repayDimensionEnum(RepayDimensionEnum.ORDER)
                        .repayAmount(null)
                        .build();
            }

            Map<String, Integer> checkResult = repayCheckService.check(req.getBank(), plans, req.getRepayTotal());
            Integer repayAmount = getRepayAmount(req, checkResult);
            return PreRepayResp.builder()
                    .canSplit(getRepaySplit(req, checkResult))
                    .channel(getRepayChannelEnum(req, checkResult))
                    .repayDimensionEnum(RepayDimensionEnum.ORDER)
                    .repayAmount(repayAmount)
                    .build();
        } catch (Exception e) {
            log.warn("preRepay返回异常，req{}", JSONObject.toJSONString(req), e);
            throw e;
        }
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.SELF;
    }

    private Boolean isPackageRepay(PreRepayReq req) {
        List<RepayReq.StagePlanBo> stagePlans = req.getStagePlans();
        for (RepayReq.StagePlanBo stagePlanBo : stagePlans) {
            for (RepayReq.StagePlanBo stagePlanBo0 : stagePlans) {
                if (!stagePlanBo.getStageOrderNo().equals(stagePlanBo0.getStageOrderNo())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 是否需要订单拆分， 默认是false, 如果需要自定义，请实现IRepaySplitCustom接口,并配置fundcore_repay_can_split，填写bank即可
     *
     * @param repayReq
     * @param checkResult
     * @return
     */
    private Boolean getRepaySplit(PreRepayReq repayReq, Map<String, Integer> checkResult) {
        Boolean canSplit = false;
        List<String> canSplitByBank = repayConfigs.getCanSplit();
        if (canSplitByBank != null && canSplitByBank.contains(repayReq.getBank())) {
//            canSplit = repaySplitCustomFactory.execute(repayReq.getBanxk(), repayReq, checkResult);
            canSplit = true;
        }
        return canSplit;
    }

    /**
     * 提前结清，需要调资方的结清试算，赋值到repayAmount, 配置fundcore_split_warranty_fee, 如果不需要默认null
     *
     * @param repayReq
     * @param checkResult
     * @return
     */
    private Integer getRepayAmount(PreRepayReq repayReq, Map<String, Integer> checkResult) {
        if (repayConfigs.getSplitForWarrantyFee().contains(repayReq.getBank())
                && checkResult.containsKey(RepayCheckEnum.SETTLE_ADVANCE.toString())) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
            // 如果资方的状态是已结清，不再走提前结清试算
            if (StageOrderStatus.PAY_OFF.toString().equals(stageOrder.getFundStatus())) {
                return null;
            }
            return commonRepayTrialService.repayTrial(repayReq, checkResult);
        } else {
            return null;
        }
    }

    /**
     * 还款渠道选择， 配置fundcore_repay_channel_config_v2， 根据资方，不同的还款类型(比如代偿前后，选择走不同的还款渠道)
     * 还可以自定义选择不同的还款渠道， 例如对于回购以后的订单可以选择自定义还款渠道。[
     *
     * @param repayReq
     * @param checkResult
     * @return
     */
    public RepayChannelEnum getRepayChannelEnum(PreRepayReq repayReq, Map<String, Integer> checkResult) {
        if (BankEnum.CEBTRUST.toString().equals(repayReq.getBank())) {
            return RepayChannelEnum.PAYMENT_SPLIT_ACCOUNT;
        }
        Map<String, String> repayChannelMap = repayConfigs.getRepayChannelConfigV2().get(repayReq.getBank());
        return Optional.ofNullable(repayChannelMap).map(map -> getRepayChannel(map, repayReq, checkResult)).orElse(RepayChannelEnum.PAYMENT);
    }

    private RepayChannelEnum getRepayChannel(Map<String, String> repayChannelMap, PreRepayReq repayReq, Map<String, Integer> checkResult) {
        // 通过自定义方式获取还款渠道
        if (repayChannelMap.containsKey(RepayChannelTypeEnum.CUSTOM.toString())) {
            RepayChannelEnum repayChannelByCustom = repayChannelCustomFactory.execute(repayReq.getBank(), repayReq, checkResult);
            if (repayChannelByCustom != null) {
                return repayChannelByCustom;
            }
        }
        if (repayChannelMap.containsKey(RepayChannelTypeEnum.ALL_CASE.toString())) {
            return RepayChannelEnum.valueOf(String.valueOf(repayChannelMap.get(RepayChannelTypeEnum.ALL_CASE.toString())));
        }
        if (repayChannelMap.containsKey(RepayChannelTypeEnum.IS_MARGINED.toString())) {
            if (checkResult.containsKey(RepayChannelTypeEnum.IS_MARGINED.toString())) {
                return RepayChannelEnum.valueOf(Optional.ofNullable(repayChannelMap.get(RepayChannelTypeEnum.IS_MARGINED.toString()))
                        .orElse(RepayChannelEnum.PAYMENT.toString()));
            }
            return RepayChannelEnum.valueOf(repayReq.getBank());
        }
        return RepayChannelEnum.PAYMENT;
    }
}
