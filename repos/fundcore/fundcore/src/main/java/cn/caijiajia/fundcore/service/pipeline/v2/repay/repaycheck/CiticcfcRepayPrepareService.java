package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createPausedProcessResult;
import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;
import static cn.caijiajia.fundcore.constant.AssetIdConstant.AssetIdMap;

/**
 * Created by huangshimin on 2019-10-22.
 */
@Slf4j
@Service
@SupportBank(BankEnum.CITICCFC)
public class CiticcfcRepayPrepareService extends AbstractRepayPrepareService {

    private static final String CITICCFC_ZSPH_BIZKEY = "fundcore_citiccfc_repay_v2";

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private Configs configs;
    @Autowired
    private FundLimitRateService fundLimitRateService;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        if (AssetIdMap.containsKey(repayTransBo.getAssetId())) {
            if (fundLimitRateService.ifLimit(repayTransBo.getBank(), null)) {
                return createPausedProcessResult(repayTransBo.getBank() + "资方限流，稍后执行");
            }
            //获取还款卡号
            String cardNo = repayTransBo.getRepayReq().getCardNo();
            //获取卡相关信息
            CardVo cardInfo = obtainCardService.getCardInfo(cardNo);
            //获取资方支持的银行卡列表
            JSONArray cardSupportBanks = configs.getCardSupportBanks().getJSONArray(repayTransBo.getBank());
            //判断是否走资方扣款且还款卡银行是否支持
            if (CITICCFC_ZSPH_BIZKEY.equals(processContext.getBizKey())
                    && CollectionUtils.isNotEmpty(cardSupportBanks)
                    && !cardSupportBanks.contains(cardInfo.getBankName())){
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK,StatusEnum.FAIL);
                if (repayTransBo.getRepayResult()==null){
                    repayTransBo.setRepayResult(new RepayResult());
                }
                repayTransBo.getRepayResult().setStatus(StatusEnum.FAIL);
                repayTransBo.getRepayResult().setRetMsg(ErrorResponse.BANK_NOT_SUPPORTED_MSG+":"+cardInfo.getBankName());
                return createSuccessProcessResult();
            }
            return repayCheckByCiticcfcZsph(processContext, repayTransBo);
        }
        return repayCheckInternal(repayTransBo);
    }

    /**
     * 通用检查逻辑
     *
     * @param repayTransBo
     * @return
     */
    private ProcessResult repayCheckInternal(RepayTransBo repayTransBo) {
        if (!AssetIdMap.containsKey(repayTransBo.getAssetId())
                || (repayTransBo.getSettle() != null && repayTransBo.getSettle())) {
            ProcessResult result = settleCheck(repayTransBo);
            if (result != null) {
                return result;
            }
        }

        //防止中信批扣处理中，11点之前不推结清信息流
        DateTime now = new DateTime();
        if ((now.getHourOfDay() < 11 && !AssetIdMap.containsKey(repayTransBo.getAssetId()))
                || commonService.isDarkness(repayTransBo.getBank())) {
            return createPausedProcessResult("当前时间暂停推送结清信息");
        }

        List<StagePlan> preStagePlans = stagePlanService.selectPlansLessThanStageNo(repayTransBo.getRepayReq().getOrderNo(), Collections.min(repayTransBo.getStageNoList()));
        if (CollectionUtils.isNotEmpty(preStagePlans)) {
            boolean haveOverOrder = preStagePlans.stream().anyMatch(plan -> {
                if (StagePlanStatusEnum.LENDING.name().equals(plan.getFundStatus())) {
                    return true;
                }
                return false;
            });

            if (haveOverOrder) {
                return createPausedProcessResult("存在资方未入账期次，暂停");
            }
        }

        return createSuccessProcessResult();
    }

    public ProcessResult settleCheck(RepayTransBo repayTransBo) {
        //获取该订单的所有分期计划
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
        //查找出所有资方状态是lending的分期
        List<StagePlan> stagePlanList = stagePlans.stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString())).collect(Collectors.toList());
        Iterator<StagePlan> iterator = stagePlanList.iterator();
        while (iterator.hasNext()) {
            StagePlan stagePlan = iterator.next();
            Date repayDate = stagePlan.getRepayDate();
            String hbStatus = stagePlan.getHbStatus();
            String fundStatus = stagePlan.getFundStatus();
            if (hbStatus.equals(StagePlanStatusEnum.PAY_OFF.name())
                    && fundStatus.equals(StagePlanStatusEnum.LENDING.name())
                    && DateUtils.compareDate(repayDate, stagePlan.getHbRepaidTime()) <= 0) {
                return createPausedProcessResult("存在结清之前没有清分的期数，先hold住");
            }

            //中信的每一期还款日都不允许做结清，所以加个判断，hold住
            if (DateUtils.compareDate(new DateTime().toDate(), stagePlan.getRepayDate()) == 0) {
                return createPausedProcessResult("当前时间是还款日，不允许结清");
            }
        }
        return null;
    }

    /**
     * CITICCFC_ZSPH 还款校验
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    private ProcessResult repayCheckByCiticcfcZsph(ProcessContext<RepayTransBo> processContext,
                                                   RepayTransBo repayTransBo) {
        return repayCheckInternal(repayTransBo);
    }
}

