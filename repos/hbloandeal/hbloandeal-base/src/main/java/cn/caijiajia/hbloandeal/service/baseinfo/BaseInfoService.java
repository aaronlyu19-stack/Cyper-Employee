package cn.caijiajia.hbloandeal.service.baseinfo;

import cn.caijiajia.hbloandeal.bo.Account;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.delegator.UserApplyInfoDelegator;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountAddUpLimitService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by chencheng on 2018/4/8.
 * 获取基本信息服务类
 */
@Service
public class BaseInfoService {


    @Autowired
    private UserApplyInfoDelegator userApplyInfoDelegator;

    @Autowired
    private AccountAddUpLimitService accountAddUpLimitService;


    public UserApplyInfo queryUserInfo(String uid) {
        return userApplyInfoDelegator.getUserApplyInfo(uid);
    }


    public Account queryAccountByBusinessType(String uid, String businessType) {
        Account account = accountAddUpLimitService.getBusinessTypeAccount(uid, businessType);
        if (account == null) {
            String bizTypeName = BizTypeCode.valueOf(businessType).getCaption();
            String errorMsg = String.format(ErrorResponseConstants.BUSINESS_TYPE_ACCOUNT_NOT_EXISTS_MESSAGE, bizTypeName);
            throw new CjjClientException(ErrorResponseConstants.BUSINESS_TYPE_ACCOUNT_NOT_EXISTS_CODE, errorMsg);
        }
        return account;
    }
}
