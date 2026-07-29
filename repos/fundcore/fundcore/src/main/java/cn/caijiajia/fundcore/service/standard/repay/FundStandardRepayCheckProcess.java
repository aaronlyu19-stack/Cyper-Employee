package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.repay.RepaymentTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.CheckNeedRepayTrailServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.RepayCheckHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.FundConfigRepayTrialCheckService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.v2.repay.RepayPrepareProcess;
import cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck.AbstractRepayPrepareService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.service.standard.repay.analyse2marker.FundStandardRepayAnalyse2Marker;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_CONTRACT_NO_SYNC;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_FUND_STANDARD_REPAY_SUC_SYNC_PLAN;
import static cn.caijiajia.fundcore.enums.YesNoEnum.NO;
import static cn.caijiajia.fundcore.enums.YesNoEnum.YES;

/**
 * 还款检查
 *
 * @author liuchenglong
 * @date 2021/12/30 下午4:14
 */
@Slf4j
@Service
public class FundStandardRepayCheckProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private IRepayCheckServiceV2 repayCheckService;

    @Autowired
    private CheckNeedRepayTrailServiceFactory checkNeedRepayTrailServiceFactory;

    @Autowired
    private RepayPrepareProcess prepareProcess;

    @Autowired
    private ContractNoSyncService contractNoSyncService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CommonRepayCheckService commonRepayCheckService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private RepayCheckHandlerFactory repayCheckHandlerFactory;

    @Autowired
    private FundConfigRepayTrialCheckService fundConfigRepayTrialCheckService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private FundStandardRepayAnalyse2Marker fundStandardRepayAnalyse2Marker;

    @Autowired
    private Configs configs;

    private static final String REPAY_CHECK_FAIL = "还款校验不通过";
    private static final String COLON = ":";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        // 处理还款校验
        dealRepayCheck(processContext, repayTransBo);

        return createSuccessProcessResult();
    }

    /**
     * 处理还款校验
     * @param processContext 还款处理上下文
     * @param repayTransBo 还款交易bo
     */
    public void dealRepayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            // 灵活还款，判断是逾期还款 或者 （订单已经回购，请求过来是提前结清），如果满足就不推送还款申请给资方，直接流程结束
            if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId())) {
                processContext.addFact(DecisionInputConstant.FACT_FUND_STANDARD_NO_SEND_REPAY_REQUEST_FLAG, RepaymentTypeEnum.OVERDUE_REPAY.equals(repayTransBo.getRepaymentType()) || getBuyBackFlag(repayTransBo)
                        || settleAdvanceAndBuyBack(repayTransBo) ? YesNoEnum.YES : YesNoEnum.NO);
            }

            // 如果不推送还款信息流，也就是上面灵活还款校验通过，则不需要校验还款参数，否则正常校验
            if (YesNoEnum.YES.name().equals(MapUtil.getStr(processContext.getFacts(), DecisionInputConstant.FACT_FUND_STANDARD_NO_SEND_REPAY_REQUEST_FLAG))) {
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            } else {
                Map<String, Integer> checkResult = repayCheckHandlerFactory.handlerRepayCheck(repayTransBo);
                // 不在灰度内，走之前的流程
                if (checkResult == null) {
                    checkResult = repayCheckService.check(repayTransBo);
                }
                repayTransBo.setResultMap(checkResult);

                log.info("还款检查结果 bizSerial={} checkResult={}", repayTransBo.getBizSerial(), JSON.toJSONString(repayTransBo.getResultMap()));
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
                repayTransBo.getResultMap().forEach(processContext::addFact);
            }

            boolean repayCheckGray = repayTransBo.isRepayCheckGrayFlag() || standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId());

            // 添加还款试算标识
            boolean needRepayTrial;
            if (repayCheckGray) {
                needRepayTrial = fundConfigRepayTrialCheckService.checkNeedRepayTrial(repayTransBo);
                fundStandardRepayAnalyse2Marker.analyse2Marker(repayTransBo);
            } else {
                needRepayTrial = checkNeedRepayTrailServiceFactory.checkNeedRepayTrail(repayTransBo);
            }
            if (needRepayTrial) {
                processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.YES);
            } else {
                processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.NO);
            }

            //按照数禾标准对接的轻资产资金方还款数据准备
            AbstractRepayPrepareService repayPrepareService = prepareProcess.findSupportService(repayTransBo.getBank());
            if (Objects.nonNull(repayPrepareService)) {
                repayPrepareService.repayCheck(processContext, repayTransBo);
            }

            // 判断是否需要协议号共享
            SparklingStrategyOutBo.FundConfiguration fundConfiguration = repayTransBo.getSparklingStrategyOutBo().getFundConfiguration();

            // 灵活还款的提前结清 和 最后一期到期结清，不需要同步还款计划
            if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId())) {
                boolean settle = repayTransBo.getSettle() != null ? repayTransBo.getSettle() : false;
                processContext.addFact(FACT_FUND_STANDARD_REPAY_SUC_SYNC_PLAN, settle || anyRepayNoQueryPlan(repayTransBo) ? YesNoEnum.NO.name() : YesNoEnum.YES.name());
            }

            // 后续迁移到了资金配置中心，CreditContractInfo再校验的时候会提前塞，这边为空并且sp有配置，就是要走协议号同步
            // 灰度内的，不走sp的协议号校验
            if (!repayCheckGray && fundConfiguration != null && CollectionUtils.isNotEmpty(fundConfiguration.getCardNoContractChannel())) {
                Map<String, CreditContractInfo> contractNo = contractNoSyncService.getContractNo(repayTransBo.getRepayReq().getCardNo());
                List<CreditContractInfo> creditContractInfoList = fundConfiguration.getCardNoContractChannel().stream().filter(contractNo::containsKey).map(contractNo::get).collect(Collectors.toList());

                // 判断协议号是否为空并且为空的话是否需要跳过
                if (CollectionUtils.isEmpty(creditContractInfoList) && !fundConfiguration.isNoCardNoContractNoIsSkip()) {
                    throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, repayTransBo.getRepayReq().getCardNo() + "不存在可同步的签约协议");
                }

                if (CollectionUtils.isNotEmpty(creditContractInfoList)) {
                    repayTransBo.setCreditContractInfo(creditContractInfoList.get(0));
                }
            }

            // 有接口，就通过单独的节点同步
            if (repayTransBo.getCreditContractInfo() != null
                    && fundGatewayAdaptor.getFundGwConfigByKey(repayTransBo.getBank(), TransCodeEnum.CONTRACT_NO_SYNC) != null
                    && notSyncRepayContractNo(repayTransBo.getBank()) && syncContractNoAndChangeRepayCard(repayTransBo, processContext.getFacts())) {
                processContext.addFact(FACT_CONTRACT_NO_SYNC, YesNoEnum.YES.name());
            }

        } catch (Exception e) {
            log.warn(REPAY_CHECK_FAIL, e);
            RepayResult result = RepayResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(REPAY_CHECK_FAIL + COLON + e.getMessage())
                    .build();
            repayTransBo.setRepayResult(result);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        }
    }

    /**
     * 判断还款卡是否和借款卡一致，不一致需要走同步协议号接口和变更还款卡流程
     *
     * 默认是true
     * @param repayTransBo 还款上下文
     * @return 结果
     */
    private boolean syncContractNoAndChangeRepayCard(RepayTransBo repayTransBo, Map<String, Object> factsMap) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get(CommonConstant.SYNC_CONTRACT_NO_AND_CHANGE_REPAY_CARD))
                .orElse(null);
        // 为空或者不包含当前bank，直接返回true
        if (CollectionUtils.isEmpty(configBankList) || !configBankList.contains(repayTransBo.getBank())) {
            return true;
        }
        boolean repayCardNoEqualsLendCardNo = repayTransBo.isRepayCardNoEqualsLendCardNo();
        // 判断还款卡和放款卡是否一致，一致的话不需要走同步协议号和变更还款卡流程
        if (repayCardNoEqualsLendCardNo) {
            // 将还款卡变更标志上下文改为NO
            factsMap.put(DecisionInputConstant.FACT_NEED_CHANGE_REPAY_CARD_FLAG, NO.name());
            return false;
        }
        return true;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 灵活还款最后一期不需要同步查询还款计划
     *
     * @param repayTransBo
     * @return
     */
    private boolean anyRepayNoQueryPlan(RepayTransBo repayTransBo) {
        try {
            RepayReq.StagePlanBo stagePlanBo = repayTransBo.getRepayReq().getStagePlans().stream().max(Comparator.comparingInt(RepayReq.StagePlanBo::getStage)).get();
            boolean isLastStage = stagePlanBo.getStage().equals(stagePlanBo.getTotalStage());
            return isLastStage && RepaymentTypeEnum.DUE_REPAY.equals(repayTransBo.getRepaymentType());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 订单是否是提前结清 并且 已经回购
     * @param repayTransBo
     * @return
     */
    private boolean settleAdvanceAndBuyBack(RepayTransBo repayTransBo) {
        return commonRepayCheckService.isSettleAdvance(repayTransBo) && getBuyBackFlag(repayTransBo);
    }

    private boolean getBuyBackFlag(RepayTransBo repayTransBo) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(repayTransBo.getStageNoList(), repayTransBo.getOrderNo());
        return stagePlans.stream().anyMatch(stagePlan -> BuybackTagEnum.BUYBACK.name().equals(stagePlan.getFundPreStatus()));
    }

    /**
     *  还款阶段不通过接口同步协议号
     * @param bank
     * @return
     */
    public boolean notSyncRepayContractNo(String bank) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get(CommonConstant.REPAY_NOT_SYNC_CONTRACT_NO))
                .orElse(null);
        if (CollectionUtils.isEmpty(configBankList)) {
            return true;
        }
        return !configBankList.contains(bank);
    }

}
