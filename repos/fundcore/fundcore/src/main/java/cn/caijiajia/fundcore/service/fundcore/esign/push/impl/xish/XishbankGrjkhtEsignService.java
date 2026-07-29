package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xish;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 数禾借款服务协议
 *
 * @author 胡彪
 * @date 2019-09-28
 */
@Slf4j
@Service
public class XishbankGrjkhtEsignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public void param(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo, Map<String, Object> param) {

        Date now = new Date();

        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(lendForm.getUid());

        param.put(ContractConstant.CONTRACT_NO_NEW, lendForm.getStageOrderNo());
        param.put(ContractConstant.USER_ID_NO, resp.getIdentificationNo());
        param.put(ContractConstant.USER_NAME, resp.getName());
        param.put(ContractConstant.USER_EMAIL, resp.getEmail() == null ? "" : resp.getEmail());
        param.put(ContractConstant.USER_MOBILE, resp.getMobile());
        param.put(ContractConstant.CONTACT_ADDR, resp.getIdentAddress());
        param.put(ContractConstant.PRINCIPLE, MoneyUtil.fen2Yuan(lendForm.getAmount()).toString());
        param.put(ContractConstant.STAGE, Integer.toString(lendForm.getTotalStage()));
        param.put(ContractConstant.LOAN_END_DATE, DateUtils.dateToString(DateUtils.addMonth(now, lendForm.getTotalStage()), DateStyle.YYYY_MM_DD_CN));
        //贷款利率
        param.put(ContractConstant.FEE_RATE, 7.9);
        param.put(ContractConstant.SIGN_DAY, DateUtils.dateToString(now, DateStyle.YYYY_MM_DD_CN));
    }
}
