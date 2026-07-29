package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.ccicbank;

import cn.caijiajia.bankgateway.common.bo.GetLoanUseResp;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 华能信托个人借款合同
 *
 * @author 胡彪
 * @date 2019-09-28
 */
@Slf4j
@Service
public class HntrustJkhtEsignService implements IESignMsgSendService {

    @Autowired
    private Configs configs;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;


    @Override
    public void param(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo, Map<String, Object> param) {
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(lendForm.getUid());
        CardVo creditCardVo = obtainCardService.getCardInfo(lendForm.getDebitCardNo());

        param.put(ContractConstant.CONTRACT_NO, lendResult.getContractNo());
        param.put(ContractConstant.USER_NAME, resp.getName());
        param.put(ContractConstant.CONTACT_ADDR, resp.getIdentAddress());
        param.put(ContractConstant.USER_MOBILE, resp.getMobile());
        param.put(ContractConstant.USER_ID_NO, resp.getIdentificationNo());
        param.put(ContractConstant.CAPITAL_PRINCIPLE, FeeToMaxUtils.change(MoneyUtil.fen2Yuan(lendForm.getAmount()).intValue()));
        param.put(ContractConstant.STAGE, Integer.toString(lendForm.getTotalStage()));

        String loanUser = "个人综合消费";
        Map<String, List<GetLoanUseResp>> loanUseConfig = configs.getLoanUseConfig();
        if (MapUtils.isNotEmpty(loanUseConfig)) {
            List<GetLoanUseResp> loanUserList = loanUseConfig.get(lendForm.getBank());
            if (CollectionUtils.isNotEmpty(loanUserList)) {
                loanUser = loanUserList.stream().filter(obj -> obj.getKey().equals(lendForm.getComUseType())).map(GetLoanUseResp::getLabel).findFirst().orElse("个人综合消费");
            }
        }
        param.put(ContractConstant.LOAN_USE, loanUser);
        param.put(ContractConstant.YEAR_INTEREST_RATE, lendResult.getInterestRate());
        param.put(ContractConstant.LEND_CARD_NAME, creditCardVo == null ? "" : creditCardVo.getBankName());
        param.put(ContractConstant.LEND_CARD_NO, lendForm.getDebitCardNo());
        param.put(ContractConstant.REPAY_CARD_NAME, creditCardVo == null ? "" : creditCardVo.getBankName());
        param.put(ContractConstant.REPAY_CARD_NO, lendForm.getDebitCardNo());
        param.put(ContractConstant.ACCOUNT_NO, lendResult.getTrustAccountNo());
        param.put(ContractConstant.SIGN_DAY, DateUtils.dateToString(lendResult.getActualLendDt(), DateStyle.YYYY_MM_DD_CN));

    }

}
