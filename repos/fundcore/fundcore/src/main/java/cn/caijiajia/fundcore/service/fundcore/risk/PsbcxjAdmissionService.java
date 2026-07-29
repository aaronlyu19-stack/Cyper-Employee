package cn.caijiajia.fundcore.service.fundcore.risk;

import cn.caijiajia.bankgateway.common.constant.MissingDataEnum;
import cn.caijiajia.bankgateway.common.req.QueryAdmissionResultReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.joda.time.DateTime;
import org.joda.time.Years;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@SupportBank(value = BankEnum.PSBCXJ)
@Service
public class PsbcxjAdmissionService implements IAdmissionService {

    @Autowired
    private CommonAdmissionService commonAdmissionService;

    @Override
    public List<MissingDataEnum> queryMissingData(QueryAdmissionResultReq req) {
        List<MissingDataEnum> missingDataEnums = commonAdmissionService.queryMissingData(req);
        checkAge(missingDataEnums);
        commonAdmissionService.checkCardIdIsUnPass(missingDataEnums);
        commonAdmissionService.checkCompanyName(missingDataEnums);
        commonAdmissionService.checkContactIsUnPass(missingDataEnums);
        commonAdmissionService.checkDebitCardIsUnPass(missingDataEnums);
        return missingDataEnums;
    }

    public void checkAge(List<MissingDataEnum> missingDataEnums) {
        UserApplyInfoResp userInfo = USER_INFO.get();
        Optional.ofNullable(userInfo).map(UserApplyInfoResp::getIdentificationNo).ifPresent(useruser -> {
            DateTime birthDay = new DateTime(DateUtils.stringToDate(userInfo.getIdentificationNo().substring(6, 14), "yyyyMMdd"));
            int age = Years.yearsBetween(birthDay, new DateTime()).getYears();
            if (age < 21 || age > 60) {
                missingDataEnums.add(MissingDataEnum.AGE_OUT_REGION);
            }
        });
    }

}
