package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.zybank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Map;

/**
 * 中原银行-借款合同
 */
@Slf4j
@Service
public class ZybankJkhtESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private DefaultLprInfoResolveService defaultLprInfoResolveService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private ConfigurationService configurationService;
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        CardVo deditCardVo = obtainCardService.getCardInfo(order.getLendCardNo());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> params = Maps.newHashMap();
        BigDecimal amount = new BigDecimal(order.getAmount()).divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        String zybankRate = configurationService.getInterestRate(lendForm.getBank(), lendForm.getAssetId());
        if(order!=null&&order.getFundInterestRate()!=null){
            zybankRate=order.getFundInterestRate().toString();
        }
        LprQueryResult lprInfo = defaultLprInfoResolveService.getLprInfo(BankEnum.AIBANK.name());
        if (null == lprInfo || StringUtils.isBlank(lprInfo.getBaseRate())) {
            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
        }
        String baseRate = lprInfo.getBaseRate();
        BigDecimal baseRateValue = new BigDecimal(baseRate).multiply(BigDecimal.valueOf(100));
        BigDecimal lprRate = new BigDecimal(zybankRate).subtract(baseRateValue);
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userMobile", userInfo.getMobile());
        params.put("userEmail", userInfo.getEmail());
        params.put("contactAddr", userInfo.getIdentAddress());
        params.put("lendCardNo", deditCardVo.getCardNo());
        params.put("lendCardName", deditCardVo.getBankName());
        params.put("capitalPrinciple", FeeToMaxUtils.change(amount.doubleValue()));
        params.put("principle", amount);
        params.put("stage", order.getTotalStage());
        params.put("loanStartDate", new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(order.getBizDate()));
        params.put("loanEndDate", new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(new DateTime(order.getBizDate()).plusMonths(order.getTotalStage()).toDate()));
        params.put("quotationrate", String.valueOf(baseRateValue));
        params.put("interestrate", String.valueOf(lprRate.multiply(BigDecimal.valueOf(100))));
        params.put("feeRate", zybankRate);
        params.put("repaymentDay", new DateTime().getDayOfMonth());
        params.put("contractNoNew", order.getTransSerial());
        params.put("signDay", new SimpleDateFormat(DateStyle.YYYY_MM_DD_EN.getValue()).format(order.getBizDate()));
        //还款卡账户
        params.put("repayCardNo",deditCardVo.getCardNo());
        //还款卡开户银行名称
        params.put("repayCardName",deditCardVo.getBankName());
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
