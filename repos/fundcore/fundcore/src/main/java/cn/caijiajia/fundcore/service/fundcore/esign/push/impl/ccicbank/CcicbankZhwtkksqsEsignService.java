package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.ccicbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 账户委托扣款授权书
 *
 * @author 胡彪
 * @date 2019-09-28
 */
@Slf4j
@Service
public class CcicbankZhwtkksqsEsignService implements IESignMsgSendService {

    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public void param(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo, Map<String, Object> param) {
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(lendForm.getUid());
        CardVo creditCardVo = obtainCardService.getCardInfo(lendForm.getDebitCardNo());

        param.put(ContractConstant.USER_NAME, resp.getName());
        param.put(ContractConstant.USER_ID_NO, resp.getIdentificationNo());
        param.put(ContractConstant.CARD_NO, lendForm.getDebitCardNo());
        param.put(ContractConstant.BANK_NAME, creditCardVo == null ? "" : creditCardVo.getBankName());
        param.put(ContractConstant.BIND_TIME, DateUtils.dateToString(lendTransBo.getLendProcess().getDocTime(), DateStyle.YYYY_MM_DD_CN));
        param.put(ContractConstant.REPAY_CHANNEL, "");
    }
}
