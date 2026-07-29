package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.LendTrialBo;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.CommonAnnualInterestRateService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * 通过资方放款试算接口获取对客年化利率
 */
@SupportBank(value = BankEnum.FENQILEFUND, supportBanks = {BankEnum.PPDAIFUND, BankEnum.WLSKFUND,
        BankEnum.HBXJBANK, BankEnum.SMYFUND, BankEnum.DUXIAOMAN,BankEnum.SGFQ,BankEnum.XIAOHUIFU,BankEnum.LXJFUND
})
@Service
public class AnnualInterestRateByTrial extends CommonAnnualInterestRateService {
    private static final Logger logger = LoggerFactory.getLogger(AnnualInterestRateByTrial.class);
    private static final Integer DEFAULT_LEND_AMOUNT = 5000 * 100;
    //湖北消金最高可借额度
    private static final Integer HBXJ_MAX_AMOUNT = 50000 * 100;
    @Resource
    private CreditInfoService creditInfoService;
    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 通过资方放款试算接口获取对客年化利率, 金额为授信可用额度
     *
     * @param req  试算req
     * @return 年化利率
     */
    @Override
    public String getAnnualInterestRate(AnnualInterestReq req) {
        try {
            logger.info("通过资方放款试算接口获取对客年化利率req=[{}]", JSON.toJSONString(req));
            JSONObject dataJson = new JSONObject();
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(req.getUid()).bank(req.getBank())
                    .assetId(req.getAssetId()).build());
            List<String> creditStatusEnumList = Arrays.asList(CreditStatusEnum.SUCCESS.name(), CreditStatusEnum.AUTHORIZED.name());
            if (creditInfo == null || !creditStatusEnumList.contains(creditInfo.getCreditStatus())) {
                return null;
            }
            dataJson.put("creditInfo", creditInfo);
            LendTrialBo lendTrialBo = LendTrialBo.builder()
                    .bankAccountNo(StringUtils.isBlank(creditInfo.getBankAccountNo())
                            ? creditInfo.getCertNo() : creditInfo.getBankAccountNo())
                    .loanAmount(getLoanAmount(creditInfo))
                    .data(dataJson)
                    .uid(creditInfo.getUid())
                    .stageNo(req.getStageTerm()).build();
            LendTrialResult lendTrialResult = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.LEND_TRIAL, JSON.toJSONString(lendTrialBo), LendTrialResult.class);

            if (lendTrialResult != null && StatusEnum.SUCCESS.equals(lendTrialResult.getStatus())) {
                return lendTrialResult.getRatioYear();
            }
        } catch (Exception e) {
            logger.warn("通过资方放款试算接口获取对客年化利率失败", e);
//            throw new CjjClientException(ErrorResponse.RATE_NOT_EXIT_CODE, ErrorResponse.RATE_NOT_EXIT_MSG);
        }
        return null;
    }

    private Integer getLoanAmount(CreditInfo creditInfo) {
        Integer loanAmount = DEFAULT_LEND_AMOUNT;
        if (creditInfo != null) {
            loanAmount = Optional.ofNullable(creditInfo.getCreditAvailableLimit()).orElse(Optional.ofNullable(creditInfo.getCreditLimit()).orElse(DEFAULT_LEND_AMOUNT));
        }
        //湖消最大可借额度5万，超过按照5万来试算
        if (creditInfo != null && creditInfo.getChannel().equals(BankEnum.HBXJBANK.name()) && loanAmount > HBXJ_MAX_AMOUNT){
            loanAmount = HBXJ_MAX_AMOUNT;
        }
        logger.info("通过资方放款试算接口获取对客年化利率loanAmount=[{}]", loanAmount);
        return loanAmount;
    }
}
