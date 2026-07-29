package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.DarkPeriodModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayCheckModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayControlModule;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.repayfront.common.constant.BizFlowBizKeyConstant;
import cn.caijiajia.repayfront.common.enums.EarlySettlePageType;
import cn.caijiajia.repayfront.common.req.RepayRuleConfReq;
import cn.caijiajia.repayfront.common.req.SettleShowCheckReq;
import cn.caijiajia.repayfront.common.resp.RepayRuleConfResp;
import cn.caijiajia.repayfront.common.resp.SettleShowCheckResp;
import cn.caijiajia.repayfront.configuration.ConfigsFunction;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.domain.bo.SettleShowContext;
import cn.caijiajia.repayfront.service.IRepayRuleConfigService;
import cn.caijiajia.repayfront.service.IRepayRuleService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/09/19 11:34
 */
@Service
@Slf4j
public class RepayRuleServiceImpl implements IRepayRuleService {


    @Autowired
    private IFundConfigGather fundConfigGather;
    @Autowired
    private ConfigsFunction configFunctions;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private IRepayRuleConfigService repayRuleConfigService;


    /**
     * 还款规则配置信息
     * @param repayRuleConfReq
     * @return
     */
    @Override
    public RepayRuleConfResp repayRuleConfig(RepayRuleConfReq repayRuleConfReq) {
        RepayControlModule repayControlModule = repayRuleConfigService.getRepayControlModule(repayRuleConfReq.getAssetBank(), repayRuleConfReq.getAssetId(), repayRuleConfReq.getUid());
        if(repayControlModule != null){
            RepayRuleConfResp repayRuleConfResp = RepayRuleConfResp.builder()
                    .assetBank(repayRuleConfReq.getAssetBank())
                    .assetId(repayRuleConfReq.getAssetId())
                    .earlyRepay(BooleanUtils.isFalse(repayControlModule.getEarlyRepay()))
                    .earlyRepayLimitDays(repayControlModule.getEarlyRepayLimitDays())
                    .expireRepay(BooleanUtils.isFalse(repayControlModule.getExpireRepay()))
                    .appBeforePartRepayExceed(BooleanUtils.isFalse(repayControlModule.getAppBeforePartRepayExceed()))
                    .clearEarlyOnlyLastPlan(BooleanUtils.isFalse(repayControlModule.getClearEarlyOnlyLastPlan()))
                    .repayLimitDay(repayControlModule.getRepayLimitMsg() != null ? repayControlModule.getRepayLimitMsg().getDay() : null)
                    .fundSettlePocketDeduction(getFundSettlePocketDeduction(repayRuleConfReq.getAssetBank(), repayRuleConfReq.getAssetId(), repayRuleConfReq.getUid()))
                    .containClearEarlyFee(fundConfigGather.checkContainClearEarlyFee(repayRuleConfReq.getProductCd(),repayRuleConfReq.getAssetBank(),repayRuleConfReq.getAssetId()))
                    .build();
            //获取还款黑暗期配置
            DarkPeriodModule darkPeriodModule = repayRuleConfigService.getDarkPeriodModule(repayRuleConfReq.getAssetBank(), repayRuleConfReq.getAssetId(), repayRuleConfReq.getUid());
            if(darkPeriodModule != null){
                refreshDarkInfo(repayRuleConfResp,darkPeriodModule);
            }
            return repayRuleConfResp;
        }
        return null;
    }

    private Boolean getFundSettlePocketDeduction(String assetBank, String assetId, String uid) {
        RepayCheckModule repayCheckModule = repayRuleConfigService.getRepayCheckModule(assetBank, assetId, uid);
        if(repayCheckModule != null && repayCheckModule.getFundSettlePocketDeduction() != null){
            return repayCheckModule.getFundSettlePocketDeduction();
        }
        //产品已确认 默认true
        return Boolean.TRUE;
    }

    private void refreshDarkInfo(RepayRuleConfResp repayRuleConfResp, DarkPeriodModule darkPeriodModule) {
        List<RepayRuleConfResp.MultiRepayDarkVo> multiRepayDarkVoList = Lists.newArrayList();
        if(darkPeriodModule.getRepaymentDarkPeriod() != null && BooleanUtils.isTrue(darkPeriodModule.getRepaymentDarkPeriod().getDarkPeriod())){
            multiRepayDarkVoList.add(RepayRuleConfResp.MultiRepayDarkVo.builder()
                    .repayDarkStartTime(darkPeriodModule.getRepaymentDarkPeriod().getDarkStartTime())
                    .repayDarkEndTime(darkPeriodModule.getRepaymentDarkPeriod().getDarkEndTime())
                    .build());
        }

//        if(CollectionUtils.isNotEmpty(darkPeriodModule.getMultiRepayFundDarkPeriod())){
//            darkPeriodModule.getMultiRepayFundDarkPeriod().stream()
//                    .filter(item -> BooleanUtils.isTrue(item.getDarkPeriod()))
//                    .forEach(repayFundDard -> {
//                        multiRepayDarkVoList.add(RepayRuleConfResp.MultiRepayDarkVo.builder()
//                                        .repayDarkStartDate(repayFundDard.getDarkStartDate())
//                                        .repayDarkStartTime(repayFundDard.getDarkStartTime())
//                                        .repayDarkEndDate(repayFundDard.getDarkEndDate())
//                                        .repayDarkEndTime(repayFundDard.getDarkEndTime())
//                                        .build());
//                    });
//        }
        repayRuleConfResp.setMultiRepayDarkVoList(multiRepayDarkVoList);
    }

    /**
     * 还款结清展示检查
     * @param settleShowCheckReq
     * @return
     */
    @Override
    public SettleShowCheckResp settleShowCheck(SettleShowCheckReq settleShowCheckReq) {

        SettleShowContext settleShowContext = modelMapper.map(settleShowCheckReq, SettleShowContext.class);

        try {
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(configFunctions.getBizFlowBizkey(BizFlowBizKeyConstant.SETTLE_SHOW_CHECK))
                    .bizSerial(UUID.randomUUID().toString())
                    .facts(Maps.newHashMap())
                    .build();
            BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return settleShowContext;
            }).getBizflowResp();
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                log.warn("还款结清展示检查流程执行失败:" + bizflowResp.getMessage());
                return SettleShowCheckResp.builder()
                        .showEarlySettleFee(Boolean.FALSE)
                        .earlySettlePageType(EarlySettlePageType.NONE_SHOW)
                        .build();
            }
            return SettleShowCheckResp.builder()
                    .showEarlySettleFee(settleShowContext.getShowEarlySettleFee())
                    .earlySettlePageType(settleShowContext.getEarlySettlePageType())
                    .build();
        } catch (Exception e){
            log.warn("还款结清展示检查流程执行异常:" + e.getMessage());
            return SettleShowCheckResp.builder()
                    .showEarlySettleFee(Boolean.FALSE)
                    .earlySettlePageType(EarlySettlePageType.NONE_SHOW)
                    .build();
        }
    }
}
