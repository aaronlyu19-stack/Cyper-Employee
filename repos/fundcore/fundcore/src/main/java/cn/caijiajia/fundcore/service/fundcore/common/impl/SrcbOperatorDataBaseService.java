package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CertValidLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CertValidLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SrcbOperatorDataBaseService extends OperatorDataBaseAdapter {
    @Autowired
    private CertValidLogService certValidLogService;


    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getCreditResult).ifPresent(result -> {
            if (StatusEnum.SUCCESS == result.getStatus()) {
                CertValidLog certValidLog = certValidLogService.selectCertValidLogByUid(lendTransBo.getLendForm().getUid());
                String cardValidDateEnd = lendTransBo.getDataJson().getString("cardValidDateEnd");
                String idNo = lendTransBo.getDataJson().getString("idNo");
                if (certValidLog != null) {
                    if (StringUtils.isNotBlank(cardValidDateEnd) && !cardValidDateEnd.equals(certValidLog.getValid())) {
                        CertValidLog cvlog = new CertValidLog();
                        cvlog.setValid(cardValidDateEnd);
                        cvlog.setResult(StatusEnum.SUCCESS.toString());
                        certValidLogService.updateCertValidLog(lendTransBo.getLendForm().getUid(), cvlog);
                    }
                } else {
                    CertValidLog cvlog = new CertValidLog();
                    cvlog.setChannel(lendTransBo.getLendForm().getBank());
                    cvlog.setCertNo(idNo);
                    cvlog.setUid(lendTransBo.getLendForm().getUid());
                    cvlog.setValid(cardValidDateEnd);
                    cvlog.setResult(StatusEnum.SUCCESS.toString());
                    cvlog.setRsv1(lendTransBo.getLendForm().getBizSerial());
                    certValidLogService.insertCertValidLog(cvlog);
                }
            }
        });
    }

    @Override
    public String getBank() {
        return BankEnum.SRCBANK.name();
    }
}
