package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createPausedProcessResult;
import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;
import static cn.caijiajia.fundcore.enums.StatusEnum.FAIL;

/**
 * Created by huangshimin on 2019-10-22.
 */
@Slf4j
@Service
@SupportBank(BankEnum.ZJRCBANK)
public class ZjrcBankRepayPrepareService extends AbstractRepayPrepareService {

    private static final String REPAY_MODE = "repayMode";

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private Configs configs;

    @Autowired
    private CommonRepayCheckService commonRepayCheckService;

    /**
     * 紫金在这里区分，用户是什么还款方式
     *
     * @param repayTransBo
     * @return
     */
    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        String orderNo = repayTransBo.getOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);

        StagePlan minPlan = stagePlanService.getStagePlan(orderNo, Collections.min(repayTransBo.getStageNoList()));

        //如果不是从第一期开始还款，要判断下现在的还款时间是否在可以还款的时间内，并且上一期已经结清
        Integer integer = minPlan.getStageNo();
        if (integer != 1) {
            StagePlan prePlan = stagePlanService.getStagePlan(orderNo, integer - 1);
            if (StagePlanStatusEnum.LENDING.name().equals(prePlan.getFundStatus())) {
                return createPausedProcessResult("存在未结清的分期，暂停推送");
            }
        }

        //获取到借款时候的transLog
        TransLog lendTransLog = transLogService.selectLendLogByOrderNo(orderNo, TransType.LEND.name());
        JSONObject dataJson = repayTransBo.getDataJson();
        //该笔订单的放款成功时间
        dataJson.put("zjrcLendDate", DateUtils.dateToString(lendTransLog.getMerchDate(), DateStyle.YYYY_MM_DD));
        //该笔还款首期的应还款日
        dataJson.put("repayDate", StagePlanStatusEnum.PAY_OFF.name().equals(minPlan.getHbStatus()) ?
                DateUtils.dateToString(minPlan.getHbRepaidTime(), DateStyle.YYYY_MM_DD) : DateUtils.dateToString(minPlan.getRepayDate(), DateStyle.YYYY_MM_DD));

        if (Objects.equals(repayTransBo.getTransType(), TransType.REPAY.name())) {
            historyStageOrderCheck(context, repayTransBo, order);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).isSaveProcessInfo(true).build();
        }

        obtainData(repayTransBo);

        //如果还款是最后一期，走这个
        if (repayTransBo.getSettle() != null && repayTransBo.getSettle()
                && StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus())
                && DateUtils.compareDate(new Date(), minPlan.getRepayDate()) <= 0) {
            List<Integer> integerList = repayTransBo.getStageNoList();

            if (integerList.size() == 1 && integerList.get(0).equals(order.getTotalStage()) && DateUtils.compareDate(new Date(), minPlan.getRepayDate()) == 0) {
                dataJson.put(REPAY_MODE, "00");
            } else {
                dataJson.put(REPAY_MODE, "02");
            }

            context.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);

            return createSuccessProcessResult();
        } else {

            boolean isRepayAdvance = commonRepayCheckService.isRepayAdvance(stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), Collections.min(repayTransBo.getStageNoList())));
            
            dataJson.put(REPAY_MODE, repayTransBo.getIsMargin() ? "03" : isRepayAdvance ? "01" : "00");

            context.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);


        }
        return createSuccessProcessResult();
    }

    private void obtainData(RepayTransBo repayTransBo) {
        try {
            String bank = repayTransBo.getBank();

            JSONObject selfDataJson = obtainDataService.obtainDate(bank, ObtainTypeEnum.REPAY, repayTransBo);
            if (selfDataJson == null) {
                return;
            }
            if (Objects.isNull(repayTransBo.getDataJson())) {
                repayTransBo.setDataJson(selfDataJson);
                return;
            }
            repayTransBo.getDataJson().putAll(selfDataJson);
        } catch (Exception e) {
            log.warn("紫金农商还款体系化取数异常", e);
        }
    }

    private void historyStageOrderCheck(ProcessContext<RepayTransBo> context,
                                        RepayTransBo repayTransBo, StageOrder order) {
        String bank = order.getFund();
        String checkDateStr = (String) Optional.ofNullable(configs.getBankProperties())
                .map(v -> v.get(bank))
                .map(x -> x.get("repayCheckDate"))
                .orElse("2023-06-30");
        Date checkDate = DateUtils.stringToDate(checkDateStr, DateStyle.YYYY_MM_DD);
        String checkDateErrorMsg = (String) Optional.ofNullable(configs.getBankProperties())
                .map(v -> v.get(bank))
                .map(x -> x.get("checkDateErrorMsg"))
                .orElse("【内部原因】紫金存量订单没有协议号，扣款失败");
        Date bizDate = order.getBizDate();
        if (Objects.nonNull(bizDate) && bizDate.before(checkDate)) {
            repayTransBo.setRepayResult(RepayResult.builder()
                    .status(FAIL)
                    .retMsg(checkDateErrorMsg)
                    .build());
            context.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        }
    }

}

