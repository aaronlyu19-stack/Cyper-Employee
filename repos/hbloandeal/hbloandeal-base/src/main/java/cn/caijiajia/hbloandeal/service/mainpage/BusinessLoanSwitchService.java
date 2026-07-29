package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.hbloandeal.common.constant.BusinessTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.loanproduct.common.constant.AccountStatusEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class BusinessLoanSwitchService {
    @Autowired
    private Configs configs;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    static final String HAS_BUSINESS_LOAN_ACCOUNT = "hasBusinessLoanAccount";

    static final String NO_BUSINESS_LOAN_ACCOUNT = "noBusinessLoanAccount";


    public Boolean businessLoanShowBySwitch(String uid, BizTypeLimit bizTypeLimit){
        // HEAVY_ASSET,LIGHT_ASSET;
        //判断本次放款类型
        AccountStatusEnum accountStatus = null;

        String HEAVY = "HEAVY";
        String LIGHT = "LIGHT";

        List<String> businessTypeList = new ArrayList<>();
        businessTypeList.add(BusinessTypeEnum.BALANCE_TRANSFER.name());
        businessTypeList.add(BusinessTypeEnum.CASH.name());

        //重资产是bt或cash>0，轻资产为bt或cash<0.
        List<GetLimitResp> getLimitResps = creditAccountFeignClient.listLimits(uid,businessTypeList,false);

        if (CollectionUtils.isNotEmpty(getLimitResps)){
            String assetsType = getLimitResps.get(0).getAssetsType();
            if (HEAVY.equals(assetsType)){
                accountStatus = AccountStatusEnum.HEAVY_ASSET;
            }else if (LIGHT.equals(assetsType)){
                accountStatus = AccountStatusEnum.LIGHT_ASSET;
            }
        }else {
            accountStatus = AccountStatusEnum.LIGHT_ASSET;
        }

        Map<String, Map<String, Boolean>> businessloanShowByAccountType = configs.getBusinessloanShowByAccountType();
        if (bizTypeLimit != null){
            return businessloanShowByAccountType.get(HAS_BUSINESS_LOAN_ACCOUNT).get(accountStatus.name());
        }
        return businessloanShowByAccountType.get(NO_BUSINESS_LOAN_ACCOUNT).get(accountStatus.name()) ;
    }

}



