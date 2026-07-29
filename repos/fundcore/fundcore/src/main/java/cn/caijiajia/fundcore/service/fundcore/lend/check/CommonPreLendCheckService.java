package cn.caijiajia.fundcore.service.fundcore.lend.check;

import cn.caijiajia.fundcore.bo.common.PreLendCheckBo;
import cn.caijiajia.fundcore.bo.common.PreLendCheckResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditChangeDto;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.CustomerExtendInfo;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.mapper.CustomerExtendInfoMapper;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Slf4j
@Service
public class CommonPreLendCheckService implements IPreLendCheckService {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private LightAssetCreditService lightAssetCreditService;
    @Autowired
    private CustomerExtendInfoMapper customerExtendInfoMapper;
    @Override
    public PreLendCheckResult preLendCheckEnable(PreLendCheckBo preLendCheckBo) {
        String bank = preLendCheckBo.getBank();
        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(preLendCheckBo.getUid()).bank(preLendCheckBo.getBank())
                .assetId(preLendCheckBo.getAssetId()).build());

        if (creditInfo == null) {
            return PreLendCheckResult.builder()
                    .allowed(false)
                    .refuseDesc("D#999")
                    .build();
        }

        Optional.ofNullable(creditInfo.getRsv1()).ifPresent(rsv1 -> preLendCheckBo.setApplyNo(rsv1));
        preLendCheckBo.getDataJson().put("creditInfo", creditInfo);

        JSONObject selfJson = obtainDataService.obtainDate(bank, ObtainTypeEnum.PRE_LEND_CHECK, preLendCheckBo);
        if (selfJson != null) {
            preLendCheckBo.getDataJson().putAll(selfJson);
        }
        //分期乐只需要传递openid即可
        if (preLendCheckBo.getBank().equals(BankEnum.FENQILEFUND.name())) {
            preLendCheckBo.setApplyNo(creditInfo.getBankAccountNo());
        }
        try {
            PreLendCheckResult preLendCheckResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.PRE_LEND_CHECK, JSONObject.toJSONString(preLendCheckBo), PreLendCheckResult.class);
            if (null != preLendCheckResult.getYearRate() || StringUtils.isNotBlank(preLendCheckResult.getAccountStatus())) {
                CreditInfoWithBLOBs creditInfoWithBLOBs = new CreditInfoWithBLOBs();
                creditInfoWithBLOBs.setId(creditInfo.getId());
                creditInfoWithBLOBs.setFundInterestRate(preLendCheckResult.getYearRate());
                creditInfoWithBLOBs.setAccountStatus(preLendCheckResult.getAccountStatus());
                this.creditInfoService.updateCreditInfoById(creditInfoWithBLOBs);

                saveRateLog(creditInfo.getUid(), creditInfoWithBLOBs.getFundInterestRate());
                saveAccountStatusLog(creditInfo.getUid(), creditInfoWithBLOBs.getAccountStatus());
            }
            if(preLendCheckResult!=null&&preLendCheckResult.getBanApplyDate()!=null&&creditInfo.getChannel().equals(BankEnum.QHJT.name())){
                int count=customerExtendInfoMapper.getCustomerExtendInfo(creditInfo.getUid(),creditInfo.getChannel());
                log.info("CommonPreLendCheckService getCustomerExtendInfo"+count);
                CustomerExtendInfo customerExtendInfo = new CustomerExtendInfo();
                customerExtendInfo.setUid(creditInfo.getUid());
                customerExtendInfo.setFund(creditInfo.getChannel());
                customerExtendInfo.setBanApplyDate(preLendCheckResult.getBanApplyDate());
                customerExtendInfo.setExtendInfo(JSONObject.toJSONString(preLendCheckResult));
                if(count>0){
                    customerExtendInfoMapper.updateCustomerExtendInfo(customerExtendInfo);
                }else{
                    customerExtendInfoMapper.saveCustomerExtendInfo(customerExtendInfo);
                }
            }
            if (preLendCheckResult != null && StatusEnum.SUCCESS == preLendCheckResult.getStatus()) {
                return preLendCheckResult;
            }

        } catch (Exception e) {
            log.warn("{}准入接口调用失败", preLendCheckBo.getBank(), e);
        }
        return PreLendCheckResult.builder()
                .allowed(true)
                .refuseDesc("D#999")
                .build();
    }

    /**
     * 记录利率操作日志
     *
     * @param uid
     * @param interestRate
     */
    private void saveRateLog(String uid, BigDecimal interestRate) {
        if (interestRate != null) {
            lightAssetCreditService.saveChangeRateLog(CreditChangeDto.builder().bizType(OperationLogBizTypeEnum.INTEREST_RATE).uid(uid).value(interestRate.toPlainString()).build());
        }
    }

    /**
     * 记录利率操作日志
     *
     * @param uid
     * @param accountStatus
     */
    private void saveAccountStatusLog(String uid, String accountStatus) {
        if (accountStatus != null) {
            lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder().uid(uid).accountStatus(AccountStatusEnum.accountStatus2Enum(accountStatus)).build());
        }
    }

}
