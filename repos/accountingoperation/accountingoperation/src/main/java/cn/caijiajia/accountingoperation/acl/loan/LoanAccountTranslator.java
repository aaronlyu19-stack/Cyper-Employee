package cn.caijiajia.accountingoperation.acl.loan;

import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.feignclient.LoanAccountFeignClient;
import cn.caijiajia.loan.common.req.UpdateAccountLimitReq;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuyichao
 */
@Service
public class LoanAccountTranslator {

    @Autowired
    private LoanAccountFeignClient loanAccountFeignClient;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    public Account getAccount(String uid, String businessType) {
        List<GetLimitResp> getLimitResps = getLimitResps(uid, StringUtils.isNotBlank(businessType) ? Lists.newArrayList(businessType) : null);
        GetLimitResp getLimitResp = getLimitResps.get(0);
        return BeanCopyUtil.copy(getLimitResp, new Account());
    }

    public List<GetLimitResp> getLimitResps(String uid, List<String> businessTypes) {
        List<GetLimitResp> getLimitResps = creditAccountFeignClient.listLimits(uid, businessTypes, false);

        if (CollectionUtils.isEmpty(getLimitResps)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("uid=%s has no %s account", uid, JSON.toJSONString(businessTypes)));
        }
        return getLimitResps;
    }

    public void updateAccountLimit(String addLimitSerial, String accountNo, int tempLimit) {
        UpdateAccountLimitReq updateAccountLimitReq = new UpdateAccountLimitReq();
        updateAccountLimitReq.setLimit(tempLimit);
        updateAccountLimitReq.setIdempotentKey(addLimitSerial);
        loanAccountFeignClient.updateAccountLimit(accountNo, updateAccountLimitReq);
//        loanFeignDelegator.updateAccountLimit(accountNo, updateAccountLimitReq);
    }
}
