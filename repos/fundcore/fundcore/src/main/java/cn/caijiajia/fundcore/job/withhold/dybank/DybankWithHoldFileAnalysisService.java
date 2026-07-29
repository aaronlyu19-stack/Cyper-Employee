package cn.caijiajia.fundcore.job.withhold.dybank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.job.withhold.AbstractWithHoldAnalysisService;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.util.AmountUtil;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.checkerframework.checker.units.qual.A;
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
@SupportBank(value = BankEnum.DYBANK,supportBanks = {BankEnum.DYXWDBANK})
@FileGenType(value = FileGenTypeEnum.WITHHOLDFILE)
public class DybankWithHoldFileAnalysisService extends AbstractWithHoldAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    private static final String PRINCIPLE = "principle";
    private static final String INTEREST = "interest";
    private static final String FEE = "fee";
    @Autowired
    private TransLogService transLogService;
    private static final String SYMBOL = "|";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private ObtainDataService obtainData;
    @Autowired
    private FundConfigService configService;


    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andResultEqualTo(StatusEnum.SUCCESS.name())
                .andTransTypeEqualTo(TransType.INCOME.name())
                .andMerchDateEqualTo(executeDate)
                .andBankEqualTo(bank);
        List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
//        log.info("东营银行代扣指令原始数据=>{}", JSON.toJSONString(transLogs));
        return transLogs.stream().map(transLog ->
                transLog.getStageOrderNo() + SPLIT_SYMBOL + transLog.getBeginStage()
        ).collect(Collectors.toList());
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 分期号
        int stageNo = Integer.parseInt(orderAndStage[1]);

        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单不存在:" + stageOrderNo);
        }
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(stageOrderNo, stageNo);
        if (CollectionUtils.isEmpty(repayDetailLogs)) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单还款流水不存在:" + stageOrderNo);
        }
        TransLog transLog = transLogService.getLogBlobByOrderNoAndStageNoAndTransType(stageOrderNo, stageNo, TransType.INCOME.name());
        UserApplyInfoResp userInfo = obtainData.getUserInfo(stageOrder.getUid());
        if (userInfo == null) {
            throw new CjjServerException(ErrorResponse.OBTAIN_DATA_ERROR_CODE, "用户信息不存在:" + stageOrder.getUid());
        }
        CardVo cardInfo = null;
        if (StringUtil.isNotBlank(transLog.getCardNo())){
            cardInfo = obtainData.getCardInfo(transLog.getCardNo());
        }

        List<String> resultList = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        Integer gracePeriod = Optional.ofNullable(configService.getGracePeriodV2(bank, stageOrder.getAssetId()))
                .orElse(configService.getGracePeriod(bank, stageOrder.getAssetId()));
        // 交易日期
        sb.append(DateUtils.dateToString(transLog.getMerchDate(), "yyyy-MM-dd"))
                .append(SYMBOL)
                // 姓名
                .append(userInfo.getName())
                .append(SYMBOL)
                // 放款流水号
                .append(stageOrder.getTransSerial())
                .append(SYMBOL)
                // 借据号
                .append(stageOrder.getLoanReceiptNo())
                .append(SYMBOL)
                // 还款模式
                .append(getRepayMode(transLog.getSubTransType()))
                .append(SYMBOL)
                // 还款类型
                .append(getRepayType(transLog, stagePlan,gracePeriod))
                .append(SYMBOL)
                // 还款期数
                .append(stagePlan.getStageNo())
                .append(SYMBOL)
                // 还款总金额
                .append(AmountUtil.fenToYuan(transLog.getAmount()))
                .append(SYMBOL)
                // 还款本金
                .append(getRepayComment(transLog, PRINCIPLE))
                .append(SYMBOL)
                // 还款利息
                .append(getRepayComment(transLog, INTEREST))
                .append(SYMBOL)
                // 还款罚息
                .append(getRepayComment(transLog, FEE));
        if (!"OFFLINE_REPAY".equals(transLog.getDeductChannel()) && !"REPAY".equals(transLog.getTransType())
                && !"ALIPAY".equals(transLog.getDeductChannel()) && !Objects.isNull(cardInfo)) {
            // 三方支付流水号
            sb.append(SYMBOL).append(getSignNo(transLog))
                    .append(SYMBOL)
                    // 还款卡号
                    .append(transLog.getCardNo())
                    .append(SYMBOL)
                    // 还款户名
                    .append(cardInfo.getUname())
                    .append(SYMBOL)
                    // 联行号
                    .append(cardInfo.getSupernetBankNo())
                    .append(SYMBOL)
                    // 开户行地址
                    .append(cardInfo.getBankName());
        } else {
            sb.append(SYMBOL).append(SYMBOL).append(SYMBOL).append(SYMBOL).append(SYMBOL);
        }
        resultList.add(sb.toString());

        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(resultList).build();
        return JSON.toJSONString(singleAssembleResult);
    }

    private String getRepayMode(String model) {
        if ("OFFLINE".equals(model)) {
            return "02";
        }
        return "01";
    }

    private String getRepayType(TransLog transLog, StagePlan stagePlan,Integer gracePeriod) {
        LocalDate merchDate = LocalDateUtils.dateToLocalDate(transLog.getMerchDate());
        LocalDate repayDate = LocalDateUtils.dateToLocalDate(stagePlan.getRepayDate());
        // 切扣天数
        int graceDays = Optional.ofNullable(gracePeriod).orElse(0);
        LocalDate maxRepayDate = repayDate.plusDays(graceDays);
        if (Objects.equals(transLog.getBeginStage(), transLog.getEndStage())
                && (merchDate.isEqual(repayDate) || merchDate.isBefore(maxRepayDate))) {
            return "9";
        }
        if (merchDate.isBefore(repayDate)) {
            return "1";
        }
        return null;
    }

    private String getSignNo(TransLog transLog) {
        if (StringUtil.isEmpty(transLog.getRespInfo())) {
            return "";
        }
        String respInfo = transLog.getRespInfo();
        JSONObject jsonObject = JSON.parseObject(respInfo);
        return jsonObject.getString("thidPartSerial") != null ? jsonObject.getString("thidPartSerial") : "";

    }

    private String getRepayComment(TransLog transLog, String comment) {
        if (Objects.equals(transLog.getBeginStage(), transLog.getEndStage())) {
            StagePlan plan = stagePlanService.getStagePlan(transLog.getStageOrderNo(), transLog.getBeginStage());
            switch (comment) {
                case PRINCIPLE:
                    return String.valueOf(AmountUtil.fenToYuan(plan.getPrincipal()));
                case INTEREST:
                    return String.valueOf(AmountUtil.fenToYuan(transLog.getAmount() - plan.getPrincipal()));
                case FEE:
                    return "0.00";
                default:
                    return null;

            }
        } else {
            List<StagePlan> stagePlans = stagePlanService.getStagePlansBetween(transLog.getStageOrderNo(), transLog.getBeginStage(), transLog.getEndStage());
            Integer principal = stagePlans.stream().map(StagePlan::getPrincipal).reduce(Math::addExact).orElse(0);
            switch (comment) {
                case PRINCIPLE:
                    return String.valueOf(AmountUtil.fenToYuan(principal));
                case INTEREST:
                    return String.valueOf(AmountUtil.fenToYuan(transLog.getAmount() - principal));
                case FEE:
                    return "0.00";
                default:
                    return null;
            }
        }
    }
}
