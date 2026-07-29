package cn.caijiajia.fundcore.service.fundcore.credit.availablelimit;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CreditAccountResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditLimitBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
@SupportBank(value = BankEnum.SRCBANK)
public class SrcbankCreditLimitQueryService implements ICreditLimitService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public CreditLimitBo getCreditLimit(String bank, String uid, BigDecimal amount, String assetId) {

        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);
        CreditAccountResult creditAccountResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(userInfo), CreditAccountResult.class);
        if (null == creditAccountResult) {
            return null;
        }
        if (StatusEnum.SUCCESS.equals(creditAccountResult.getStatus())) {
            return CreditLimitBo.builder()
                    .creditAvailableLimit(new BigDecimal(String.valueOf(creditAccountResult.getCreditAvailableAmount())))
                    .creditLimit(new BigDecimal(creditAccountResult.getCreditLimitAmount()))
                    .build();
        }
        return null;
    }

    @Override
    public void availableLimitRecovery(String bank, String uid, BigDecimal amount, String assetId) {
        BigDecimal availableLimit = getCreditLimit(bank, uid, amount, assetId).getCreditAvailableLimit();
        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());
        if (creditInfo == null || null == availableLimit ||
                availableLimit.compareTo(BigDecimal.ZERO)<0 ||
                availableLimit.compareTo(BigDecimal.valueOf(creditInfo.getCreditLimit()))>0) {
            return;
        }
        this.creditInfoService.updateCreditAvailableAmount(creditInfo,availableLimit);
    }

    @Override
    public void availableLimitDraw(String bank, String uid, BigDecimal amount, String assetId) {
        availableLimitRecovery(bank,uid,amount,assetId);
    }

    @Override
    public void availableLimitRefresh(String bank, String uid, BigDecimal amount, String assetId) {
        availableLimitRecovery(bank,uid,amount,assetId);
    }
}
