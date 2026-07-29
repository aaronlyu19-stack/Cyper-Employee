package cn.caijiajia.fundcore.service.fundcore.risk;

import cn.caijiajia.bankgateway.common.constant.AdmissionResult;
import cn.caijiajia.bankgateway.common.constant.MissingDataEnum;
import cn.caijiajia.bankgateway.common.req.QueryAdmissionResultReq;
import cn.caijiajia.bankgateway.common.resp.QueryAdmissionResultResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static cn.caijiajia.fundcore.service.fundcore.risk.IAdmissionService.USER_INFO;

@Component
public class CommonAdmissionServiceFactory {

    @Autowired
    private CommonAdmissionService commonAdmissionService;

    @Autowired
    private List<IAdmissionService> admissionServiceList;

    @Autowired
    private Configs configs;

    public IAdmissionService findConcreteService(String bank) {
        return ServiceSupportUtils.getAnalysisService(admissionServiceList, BankEnum.valueOf(bank), commonAdmissionService);
    }

    public QueryAdmissionResultResp queryAdmissionResult(QueryAdmissionResultReq req) {
        List<MissingDataEnum> missingDataEnums = findConcreteService(req.getBank()).queryMissingData(req);
        USER_INFO.remove();
        JSONArray array = configs.getCardSupportBanks().getJSONArray(req.getBank().toString());
        return QueryAdmissionResultResp.builder()
                .missingDataList(missingDataEnums)
                .result(CollectionUtils.isNotEmpty(missingDataEnums) ? AdmissionResult.UNPASS : AdmissionResult.PASS)
                .supportDebitCardBankList(array != null ? array.toJavaList(String.class) : null)
                .build();
    }
}
