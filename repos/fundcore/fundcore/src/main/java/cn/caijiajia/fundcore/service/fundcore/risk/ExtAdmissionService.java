package cn.caijiajia.fundcore.service.fundcore.risk;

import cn.caijiajia.bankgateway.common.constant.MissingDataEnum;
import cn.caijiajia.bankgateway.common.req.QueryAdmissionResultReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@SupportBank(value = BankEnum.PPDAIFUND,supportBanks = {BankEnum.WLSKFUND})
@Service
public class ExtAdmissionService implements IAdmissionService {
    @Autowired
    private CommonAdmissionService commonAdmissionService;


    @Override
    public List<MissingDataEnum> queryMissingData(QueryAdmissionResultReq req) {
        List<MissingDataEnum> missingDataEnums = commonAdmissionService.queryMissingData(req);
        commonAdmissionService.checkCompanyName(missingDataEnums);
        commonAdmissionService.checkMarriageIsUnpass(missingDataEnums);
        return missingDataEnums;
    }
}
