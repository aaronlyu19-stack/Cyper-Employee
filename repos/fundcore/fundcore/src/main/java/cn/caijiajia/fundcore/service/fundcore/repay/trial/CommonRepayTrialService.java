package cn.caijiajia.fundcore.service.fundcore.repay.trial;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.fundconfig.common.workshop.constant.RepayTrialSceneEnum;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.common.SeqGenerateRule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.common.RepaySceneService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static cn.caijiajia.fundcore.constant.ErrorResponse.NO_SUPPORT_CODE;

/**
 * Created by zhanghao on 2019/6/27.
 */
@Slf4j
@Service
public class CommonRepayTrialService {
    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private RepaySceneService repaySceneService;

    /**
     * 获取提前结清的金额
     *
     * @param repayReq
     * @param checkResult
     * @return
     */
    public Integer repayTrial(PreRepayReq repayReq, Map<String, Integer> checkResult) {
        // 获取还款试算biz_key
        Map<String, String> repayTrialBsKey = configs.getRepayTrialBsKey();
        String bsKey = repayTrialBsKey.get(repayReq.getBank());
        BizFlowReq<RepayTransBo> executeReq = new BizFlowReq<>();
        executeReq.setBizKey(bsKey);
        executeReq.setBizSerial(UUID.randomUUID().toString());
        executeReq.setFacts(Maps.newHashMap());
        executeReq.setRequestParam(buildRepayTransBo(repayReq, checkResult));
        // todo 这边是无状态业务流
        BizflowResp<RepayTransBo> resp = bizFlowFactory.syncRunBizFlow(executeReq.getBizKey(), executeReq.getBizSerial(), executeReq.getFacts(), executeReq.getRequestParam());
        RepayTrialResp repayTrialResp = resp.getRequestParam().getRepayTrialResp();
        if (repayTrialResp != null && StatusEnum.SUCCESS == repayTrialResp.getStatus()) {
            return Optional.ofNullable(repayTrialResp.getTrialAmount()).map(trialAmount -> trialAmount.multiply(new BigDecimal(100)).intValue()).orElse(null);
        }
        log.warn("提前结清试算异常：{}", Optional.ofNullable(repayTrialResp).map(RepayTrialResp::getRetMsg).orElse("repayTrialResp返回为空"));
        throw CommonExceptionFactory.systemException;
    }

    private RepayTransBo buildRepayTransBo(PreRepayReq preRepayReq, Map<String, Integer> checkResult) {
        return RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY_TRIAL).bank(preRepayReq.getBank()).repayReq(RepayReq.builder().uid(preRepayReq.getUid()).cardNo(preRepayReq.getCardNo())
                        .orderNo(preRepayReq.getStagePlans().get(0).getStageOrderNo()).stagePlans(preRepayReq.getStagePlans()).build())
                .resultMap(checkResult).dataJson(new JSONObject()).build();
    }


    public RepayTrialResp repayTrialV2(RepayTransBo repayTransBo) {
        //生产流水号
        Map<String, Map<String, SeqGenerateRule>> rules = configs.getFundcoreSeqGenerateRule();
        if (rules.get(BizSupportEnum.REPAY_TRIAL.name()).get(repayTransBo.getBank()) != null) {
            repayTransBo.setRequestNo(sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY_TRIAL));
        }

        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
    }

    /**
     * 判断是否需要调用资方还款试算
     *
     * @param stagePlanList 还款计划
     * @return key(true - 调用 ， false - 不调用), value-场景
     */
    public Pair<Boolean, RepayTrialSceneEnum> needInvokeFundRepayTrial(List<StagePlan> stagePlanList) {
        boolean isSettleAdvance = repaySceneService.isSettleAdvance(stagePlanList);
        // 提前结清
        if (isSettleAdvance) {
            return Pair.of(true, RepayTrialSceneEnum.EARLY_SETTLE);
        }
        if (stagePlanList.size() == 1) {
            StagePlan stagePlan = stagePlanList.get(0);
            String bank = stagePlan.getFund();
            String assetId = stagePlan.getAssetId();
            // 提前还当期
            if (repaySceneService.isRepayAdvance(stagePlan)) {
                // 读取资金配置中心新还款配置，若配置当前场景下需要调用资方试算，则调用
                boolean support = repaySceneService.supportRepayAdvanceInvoke(bank, assetId);
                return Pair.of(support, RepayTrialSceneEnum.REPAY_ADVANCE);
            }

            // 到期
            if (repaySceneService.isRepayOnDueDate(stagePlan)) {
                // 读取资金配置中心新还款配置，若配置当前场景下需要调用资方试算，则调用
                boolean support = repaySceneService.supportRepayOnBillingDateInvoke(bank, assetId);
                return Pair.of(support, RepayTrialSceneEnum.REPAY_ON_BILLING_DATE);
            }
        }
        // 逾期代偿回顾前
        if (repaySceneService.isOverdueWithoutMargin(stagePlanList)) {
            // 读取资金配置中心新还款配置，若配置当前场景下需要调用资方试算，则调用
            boolean support = repaySceneService.supportOverdueRepayInvoke(stagePlanList.get(0).getFund(), stagePlanList.get(0).getAssetId());
            return Pair.of(support, RepayTrialSceneEnum.OVERDUE_REPAY);
        }
        if (repaySceneService.isEarlyRepayMulti(stagePlanList)) {
            // 提前还款多期
            throw new CjjClientException(NO_SUPPORT_CODE, "暂不支持提前还多期试算");
        }
        if (repaySceneService.existMargin(stagePlanList)) {
            // 存在代偿回购后还款
            throw new CjjClientException(NO_SUPPORT_CODE, "暂不支持代偿回购后还款试算");
        }
        throw new CjjClientException(NO_SUPPORT_CODE, "暂不支持此种场景试算");
    }
}
