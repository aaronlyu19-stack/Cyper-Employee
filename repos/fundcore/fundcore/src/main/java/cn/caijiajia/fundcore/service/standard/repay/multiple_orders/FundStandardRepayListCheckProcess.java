package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bankgateway.common.req.RepayListsReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckServiceV2;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.RepayCheckHandlerFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author huchen
 */
@Slf4j
@Service
public class FundStandardRepayListCheckProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private ContractNoSyncService contractNoSyncService;
    @Autowired
    private IRepayCheckServiceV2 repayCheckService;
    @Autowired
    private RepayCheckHandlerFactory repayCheckHandlerFactory;
    @Autowired
    private Configs configs;


    private static final String REPAY_CHECK_FAIL = "还款校验不通过";
    private static final String ORDERLIMIT = "orderLimit";
    private static final String COLON = ":";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        try {
            String bank = repayListTransBo.getBank();
            Map<String, List<RepayListsReq.StagePlanBo>> stagePlanListsMap = repayListTransBo.getStagePlanListsMap();
            Map<String, Object> orderLimitMap = configs.getBankProperties().get(ORDERLIMIT);
            Integer orderLimit = orderLimitMap.get(bank) != null ?
                    (Integer) orderLimitMap.get(bank) : (Integer) orderLimitMap.get("default");
            int sumRepayTotal = repayListTransBo.getRepayTransBoList().stream().map(RepayTransBo::getRepayReq).map(RepayReq::getRepayTotal).mapToInt(t -> t).sum();
            // 超过最大订单限制 或 上游传的明细金额和与总的金额不一致 走兜底扣 （判断是否有溢缴款、优惠卷等）
             // todo 是否在入口加校验，或者把前面两部移到这里
            if (stagePlanListsMap.size() > orderLimit || repayListTransBo.getRepayListsReq().getRepayTotal() != sumRepayTotal) {
                throw new CjjClientException(ErrorResponse.NOT_SUPPORTED_CODE, "超过最大还款订单限制或上游金额校验不一致！");
            }
            // 校验是否是正常还款、提前结清、逾期结清
            // 循环去调用还款检查
            repayListTransBo.getRepayTransBoList().forEach(repayTransBo -> {
                Map<String, Integer> checkResult = repayCheckHandlerFactory.handlerRepayCheck(repayTransBo);
                // 不在灰度内，走之前的流程
                if (checkResult == null) {
                    // 校验还款场景
                    checkRepayScreen(repayTransBo.getStagePlans());
                    // 处理签约信息
                    checkRepaySign(repayTransBo);
                    checkResult = repayCheckService.check(repayTransBo);
                }
                repayTransBo.setResultMap(checkResult);

                log.info("还款检查结果 bizSerial={} checkResult={}", repayTransBo.getBizSerial(), JSON.toJSONString(repayTransBo.getResultMap()));
            });
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            // 添加还款试算标识
            processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.YES);
        } catch (Exception e) {
            log.info("不满足还款校验！");
            RepayResult result = RepayResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(REPAY_CHECK_FAIL + COLON + e.getMessage())
                    .build();
            repayListTransBo.setRepayResult(result);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        }
        return createSuccessProcessResult();
    }

    private void checkRepaySign(RepayTransBo repayTransBo) {
        // 判断是否需要协议号共享
        SparklingStrategyOutBo.FundConfiguration fundConfiguration = repayTransBo.getSparklingStrategyOutBo().getFundConfiguration();
        if (fundConfiguration != null && CollectionUtils.isNotEmpty(fundConfiguration.getCardNoContractChannel())) {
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
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 校验还款的场景 正常 N  提前结清 S 逾期 E 其余抛异常
     *
     * @param stagePlans
     * @return
     */
    public String checkRepayScreen(List<StagePlan> stagePlans) {
        // 还款日
        LocalDate nowLocalDate = LocalDateUtils.dateToLocalDate(new Date());
        // 判断是否是正常还款
        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
        if (stagePlans.size() == 1) {
            StagePlan stagePlan = stagePlans.get(0);
            // 应还款日
            LocalDate repayLocalDate = LocalDateUtils.dateToLocalDate(stagePlan.getRepayDate());
            boolean normalRepay = repayLocalDate.isEqual(nowLocalDate);
            boolean advanceRepay = repayLocalDate.isAfter(nowLocalDate);
            // 正常还款
            if (normalRepay) {
                return "N";
            }
            // 提前还当期
            if (advanceRepay){
                return "A";
            }
        }
        // 判断是否是提前结清
        StagePlan endStagePlan = stagePlans.get(stagePlans.size() - 1);
        StagePlan beginStagePlan = stagePlans.get(0);
        // 开始期的应还款日
        LocalDate beginRepayLocalDate = LocalDateUtils.dateToLocalDate(beginStagePlan.getRepayDate());
        boolean advanceRepay = Objects.equals(endStagePlan.getStageNo(), endStagePlan.getTotalStage());
        if (advanceRepay && (beginRepayLocalDate.isAfter(nowLocalDate) || beginRepayLocalDate.isEqual(nowLocalDate))) {
            return "S";
        }
        // 判断是否是逾期还款
        if (beginRepayLocalDate.isBefore(nowLocalDate)) {
            return "E";
        }
        throw new CjjClientException(ErrorResponse.NOT_SUPPORTED_CODE, "还款时间不满足要求!");
    }
}
