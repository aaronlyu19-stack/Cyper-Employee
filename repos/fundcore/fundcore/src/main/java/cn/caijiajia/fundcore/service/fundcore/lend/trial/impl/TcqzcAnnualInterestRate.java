package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.CommonAnnualInterestRateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Created by huangshimin on 2021-05-11.
 */
@SupportBank(value = BankEnum.TCQZC)
@Service
public class TcqzcAnnualInterestRate extends CommonAnnualInterestRateService {
    private final static Logger logger = LoggerFactory.getLogger(PsbcxjAnnualInterestRate.class);

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private AccountLimitQueryService accountLimitQueryService;

    /**
     * 通过试算接口获取年化利率
     *
     * @param req 试算请求req
     * @return 年化利率
     */
    @Override
    public String getAnnualInterestRate(AnnualInterestReq req) {
        try {
            CreditInfo info = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                    .uid(req.getUid()).bank(req.getBank())
                    .assetId(req.getAssetId()).build());
            if (info == null || StringUtils.isBlank(info.getCertNo())) {
                return null;
            }
            AccountInfoResp accountInfo = accountLimitQueryService.getAccountInfo(info);
            if (StringUtils.isNotBlank(accountInfo.getRespInfo())) {
                String dailyIntRate = JSONObject.parseObject(accountInfo.getRespInfo()).getString("dailyIntRate");
                return String.valueOf(new BigDecimal(dailyIntRate).multiply(BigDecimal.valueOf(360)).divide(BigDecimal.valueOf(100)));
            }

        } catch (Exception e) {
            logger.warn("轻资产查询资方年利率失败", e);
//            throw new CjjClientException(ErrorResponse.RATE_NOT_EXIT_CODE, ErrorResponse.RATE_NOT_EXIT_MSG);
        }
        return null;
    }


}
