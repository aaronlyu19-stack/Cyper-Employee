package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.zrtrust;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 借款合同
 */
@Service
@Slf4j
public class LendContractService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private ObtainCardService obtainCardService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        return EsignMsg.builder().bizSerial(lendTransBo.getLendForm().getStageOrderNo())
                .borrowerUid(lendTransBo.getLendForm().getUid())
                .templateCode(bankESignInfo.getTemplateCode()).repair("false")
                .param(buildParams(lendTransBo)).build();
    }

    private Map<String, Object> buildParams(LendTransBo lendTransBo) {
        Map<String, Object> params = Maps.newHashMap();

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo());
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo deditCardVo = obtainCardService.getCardInfo(order.getLendCardNo());

        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        params.put("contractNoNew", lendTransBo.getStageOrderNo());
        params.put("signDay", new SimpleDateFormat("yyyy年MM月dd日").format(new Date()));
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userEmail", userInfo.getEmail());
        params.put("contactAddr", userInfo.getIdentAddress());
        params.put("userMobile", userInfo.getMobile());
        params.put("capitalPrinciple", FeeToMaxUtils.change(amount.doubleValue()));
        params.put("principle", amount);
        String feeRate = order.getInterestRate().setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        params.put("feeRate", feeRate + "%");
        params.put("bankName", deditCardVo.getBankName());
        params.put("cardNo", deditCardVo.getCardNo());
        Date currentDate = new Date();
        if (order.getBizDate() != null) {
            currentDate = order.getBizDate();
        }
        params.put("loanStartDate", new SimpleDateFormat("yyyy年MM月dd日").format(currentDate));
        params.put("loanEndDate", new SimpleDateFormat("yyyy年MM月dd日").format(new DateTime(currentDate).plusMonths(order.getTotalStage()).toDate()));
        params.put("stage", order.getTotalStage());
        params.put("bankPlanRepayDate1", new SimpleDateFormat("yyyy年MM月dd日").format(new DateTime().plusMonths(1).toDate()));
        params.put("repaymentDay", new DateTime().getDayOfMonth());
        params.put("lendCardNo", deditCardVo.getCardNo());
        params.put("lendCardName", deditCardVo.getBankName());
        params.put("repayCardNo", deditCardVo.getCardNo());
        params.put("repayCardName", deditCardVo.getBankName());
        return params;
    }
}
