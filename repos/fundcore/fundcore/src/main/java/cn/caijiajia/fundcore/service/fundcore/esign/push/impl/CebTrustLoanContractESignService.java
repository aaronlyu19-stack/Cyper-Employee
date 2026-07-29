package cn.caijiajia.fundcore.service.fundcore.esign.push.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.yuecai.ycenum.ValidationLogEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 光大信托贷款合同消息生成类
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 11:32
 * @Version 1.0
 **/
@Slf4j
@Service
public class CebTrustLoanContractESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ValidationLogService validationLogService;

    /**
     * 封装ESign消息
     *
     * @param bankESignInfo
     * @param lendTransBo
     * @return
     */
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo creditCardVo = obtainCardService.getCardInfo(order.getLendCardNo());
        ValidationLog validationLog = validationLogService.queryValidationLogByOrderNoAndStatus(stageOrderNo, ValidationLogEnum.SUCCESS.name());
        if (validationLog == null) {
            throw new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, "未查询到借款卡信息");
        }
        String repayCardNo = validationLog.getCardNo();
        CardVo deditCardVo = obtainCardService.getCardInfo(repayCardNo);
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> params = Maps.newHashMap();
        params.put("contractNoNew", stageOrderNo);
        params.put("userName", resp.getName());
        params.put("userMobile", resp.getMobile());
        params.put("userIdNo", resp.getIdentificationNo());
        params.put("lendCardName", creditCardVo.getBankName());
        params.put("lendCardNo", order.getLendCardNo());
        params.put("repayCardName", deditCardVo.getBankName());
        params.put("repayCardNo", repayCardNo);
        params.put("principle", MoneyUtil.fen2Yuan(order.getAmount()).toString());
        params.put("stage", Integer.toString(order.getTotalStage()));
        params.put("feeRate", order.getInterestRate().toString());
        params.put("loanUse", "消费");
        params.put("signDate", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        List<StagePlan> plans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);

        for (StagePlan plan : plans) {
            params.put("bankPlanRepayDate" + plan.getStageNo(), DateUtils.dateToString(plan.getRepayDate(), DateStyle.YYYY_MM_DD_CN));
            params.put("bankPlanTotalAmount" + plan.getStageNo(), MoneyUtil.fen2Yuan(plan.getTotalAmount()).toString());
            params.put("bankPlanPrincipal" + plan.getStageNo(), MoneyUtil.fen2Yuan(plan.getPrincipal()).toString());
            params.put("bankPlanInterest" + plan.getStageNo(), MoneyUtil.fen2Yuan(plan.getInterest()).toString());
        }

        for (int i = 12; i > plans.size(); i--) {
            params.put("bankPlanRepayDate" + i, "/");
            params.put("bankPlanTotalAmount" + i, 0);
            params.put("bankPlanPrincipal" + i, 0);
            params.put("bankPlanInterest" + i, 0);
        }

        eSignMsg.setParam(params);
        return eSignMsg;
    }

}
