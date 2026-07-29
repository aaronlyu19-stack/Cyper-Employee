package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.qinnobank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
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
public class QinnobankDbhEsignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public void param(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo, Map<String, Object> param) {
        LendForm lendForm = lendTransBo.getLendForm();
        Date now = new Date();
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(lendForm.getUid());
        param.put(ContractConstant.CONTRACT_NO_NEW, lendForm.getStageOrderNo());
        param.put(ContractConstant.USER_ID_NO, resp.getIdentificationNo());
        param.put(ContractConstant.USER_NAME, resp.getName());
        param.put("loanNo", "HB"+lendTransBo.getLendProcess().getApplyNo());
        param.put(ContractConstant.PRINCIPLE, MoneyUtil.fen2Yuan(lendForm.getAmount()).toString());
        param.put(ContractConstant.CAPITAL_PRINCIPLE, FeeToMaxUtils.change(MoneyUtil.fen2Yuan(lendForm.getAmount()).doubleValue()));
        param.put(ContractConstant.SIGN_DAY, DateUtils.dateToString(now, DateStyle.YYYY_MM_DD_CN));
        param.put(ContractConstant.ORDER_NO,lendForm.getStageOrderNo());
    }
}
