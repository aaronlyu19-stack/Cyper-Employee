package cn.caijiajia.fundcore.service.fundcore.lend.trial.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.LendTrialBo;
import cn.caijiajia.fundcore.bo.common.LendTrialResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.obtaindata.AnnualInterestReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.constant.rediskey.RedisKey;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.lend.trial.CommonAnnualInterestRateService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 通过资方放款试算接口获取对客年化利率
 */
@SupportBank(value = BankEnum.GOMEFUND,supportBanks = {BankEnum.ZHONGANDAI,BankEnum.JRFUND,BankEnum.YQGFUND,
        BankEnum.YXHFUND,BankEnum.CREDITFLY,BankEnum.BRQXL,BankEnum.BRFUND,BankEnum.XHQB, BankEnum.WXQZC, BankEnum.HAOFENQI,
        BankEnum.ORANGEFUND,BankEnum.HLFUND,BankEnum.XHYFUND,BankEnum.QMQB,BankEnum.HAIERGXJ,
        BankEnum.YINGXIAOHUA,BankEnum.HXHFUND})
@Service
public class AnnualInterestRateByLendAmountTrial extends CommonAnnualInterestRateService {

    private static final Logger logger = LoggerFactory.getLogger(AnnualInterestRateByLendAmountTrial.class);
    private static final Integer DEFAULT_LEND_AMOUNT = 5000 * 100;

    @Resource
    private CreditInfoService creditInfoService;
    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;
    @Autowired
    private RedisSerivce redisSerivce;


    /**
     * 通过资方放款试算接口获取对客年化利率, 金额为优先为支用金额，其次是授信可用额度
     *
     * @param req 借款试算req
     * @return 年利率
     */
    @Override
    public String getAnnualInterestRate(AnnualInterestReq req) {
        try {
            logger.info("通过资方放款试算接口获取对客年化利率req=[{}],channel=[{}],stage=[{}]",JSON.toJSONString(req));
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
                    .loanAmount(req.getAmount() > 0 ? req.getAmount() : getLoanAmount(creditInfo))
                    .data(dataJson)
                    .uid(creditInfo.getUid())
                    .stageNo(req.getStageTerm()).build();
            LendTrialResult lendTrialResult = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.LEND_TRIAL, JSON.toJSONString(lendTrialBo), LendTrialResult.class);

            if (lendTrialResult != null && StatusEnum.SUCCESS.equals(lendTrialResult.getStatus())) {
                setBenefitIdCache(req,lendTrialResult);
                return lendTrialResult.getRatioYear();
            }
        } catch (Exception e) {
            logger.warn("通过资方放款试算接口获取对客年化利率失败", e);
//            throw new CjjClientException(ErrorResponse.RATE_NOT_EXIT_CODE, ErrorResponse.RATE_NOT_EXIT_MSG);
        }
        return null;
    }

    /**
     *  获取借款金额
     * @param creditInfo 授信信息
     * @return  借款金额
     */
    private Integer getLoanAmount(CreditInfo creditInfo) {
        Integer loanAmount = DEFAULT_LEND_AMOUNT;
        if (creditInfo != null) {
            loanAmount = Optional.ofNullable(creditInfo.getCreditAvailableLimit()).orElse(Optional.ofNullable(creditInfo.getCreditLimit()).orElse(DEFAULT_LEND_AMOUNT));
        }
        logger.info("通过资方放款试算接口获取对客年化利率loanAmount=[{}]", loanAmount);
        return loanAmount;
    }


    /**
     * 权益id
     *
     * @param req 试算req
     * @param lendTrialResult 试算返回结果
     */
    private void setBenefitIdCache(AnnualInterestReq req,LendTrialResult lendTrialResult){
        if(StringUtils.isBlank(req.getBizSerial()) || StringUtils.isBlank(lendTrialResult.getBenefitId())){
            return;
        }
        redisSerivce.set(String.format(RedisKey.BENEFIT_ID, req.getBank() ,req.getUid(),req.getBizSerial()),
                lendTrialResult.getBenefitId(), 10, TimeUnit.MINUTES);


    }

}