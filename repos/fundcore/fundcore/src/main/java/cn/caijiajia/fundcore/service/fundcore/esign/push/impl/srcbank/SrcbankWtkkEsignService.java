package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.srcbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 上海农商资方扣款授权书
 *
 * @author 胡彪
 * @date 2019-09-28
 */
@Slf4j
@Service
public class SrcbankWtkkEsignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private ValidationLogService validationLogService;


    @Override
    public void param(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo, Map<String, Object> param) {
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(lendForm.getUid());
        param.put("userName", resp.getName());
        param.put("userIdNo", resp.getIdentificationNo());
        Date signDate = new Date();
        if(StringUtils.isNotBlank(lendForm.getDebitCardNo()) && StringUtils.isNotBlank(lendForm.getUid())) {
            ValidationLog validationLog = validationLogService.querySuccessValidationLog(lendForm.getUid(), lendForm.getDebitCardNo());
            if(validationLog != null) {
                signDate = validationLog.getCreatedAt();
            }
        }
        param.put("signDate", DateUtils.dateToString(signDate, DateStyle.YYYY_MM_DD_CN));
        param.put("signDay", DateUtils.dateToString(signDate, DateStyle.YYYY_MM_DD_CN));
    }
}
