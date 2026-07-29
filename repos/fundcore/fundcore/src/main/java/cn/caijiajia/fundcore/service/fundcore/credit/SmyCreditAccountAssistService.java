package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.req.ApplyCreditReq;
import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.resp.ApplyCreditResp;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CreditAccountResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditAccountRespExtend;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.impl.CommonCreditAccountService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;

@Slf4j
@Service
@SupportBank(value = BankEnum.SMYFUND)
public class SmyCreditAccountAssistService implements ICreditAccountService {
    @Autowired
    protected CreditInfoService creditInfoService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CommonCreditAccountService commonCreditAccountService;
    @Autowired
    private FundCoreService fundCoreService;
    @Override
    public ApplyCreditResp applyCredit(ApplyCreditReq applyCreditReq) {
        return commonCreditAccountService.applyCredit(applyCreditReq);
    }

    @Override
    public CreditAccountResp getCreditAccountInfo(CreditAccountReq req) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(req.getUid()).bank(req.getBank())
                .assetId(req.getAssetId()).build());
        String creditStatus = creditInfo == null ? null : creditInfo.getCreditStatus();
        if (creditInfo == null || !CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            return buildCreditAccountResp(req.getUid(), 0, 0, 0, null, null, creditStatus);
        }

        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, req.getUid());
        dataJson.put(GwParamKeyConstant.CREDIT_NO, creditInfo.getRsv1());
        CreditAccountResult resp = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(dataJson), CreditAccountResult.class);
        if (resp != null && StatusEnum.SUCCESS == resp.getStatus()) {
            CreditInfoWithBLOBs creditInfoWithBLOBs = new CreditInfoWithBLOBs();
            creditInfoWithBLOBs.setCreditAvailableLimit(resp.getCreditAvailableAmount());
            creditInfoWithBLOBs.setCreditLimit(resp.getCreditLimitAmount());
            creditInfoWithBLOBs.setFundInterestRate(resp.getRate());
            creditInfoWithBLOBs.setUserType(resp.getUserType());
            creditInfoWithBLOBs.setId(creditInfo.getId());
            creditInfoWithBLOBs.setAccountStatus(resp.getAccountStatus());
            creditInfoWithBLOBs.setRsv2(DateUtils.dateToString(resp.getCreditEndDt(), DateStyle.YYYY_MM_DD_HH_MM_SS));
            creditInfoService.updateCreditInfoById(creditInfoWithBLOBs);
            return buildCreditAccountResp(req.getUid(), resp.getCreditLimitAmount(), resp.getCreditAvailableAmount(),
                    resp.getCreditAvailableAmount(), resp.getCreditEndDt(), resp.getRate(), creditStatus);
        }
        return buildCreditAccountResp(req.getUid(), 0, 0, 0, null, null, creditStatus);
    }

    /**
     * 获取授信账户信息
     * @param req
     * @return
     */
    @Override
    public CreditAccountRespExtend getCreditAccountInfoCommon(@NotNull CreditAccountReq req) {
        try {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(req.getUid()).bank(req.getBank())
                    .assetId(req.getAssetId()).build());
            if (creditInfo != null && CreditStatusEnum.SUCCESS.name().equals(creditInfo.getCreditStatus())) {
                if(StringUtils.isNotBlank(creditInfo.getAccountStatus())){
                    return buildCreditAccountRespExtend(req.getUid(), creditInfo.getCreditLimit(), creditInfo.getCreditAvailableLimit(),
                            creditInfo.getCreditAvailableLimit(), creditInfo.getCreditAt(), creditInfo.getFundInterestRate(), creditInfo.getAccountStatus());
                }
                JSONObject dataJson = new JSONObject();
                dataJson.put(GwParamKeyConstant.UID, req.getUid());
                dataJson.put(GwParamKeyConstant.CREDIT_NO, creditInfo.getRsv1());
                CreditAccountResult resp = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(dataJson), CreditAccountResult.class);
                if (resp != null && StatusEnum.SUCCESS == resp.getStatus()) {
                    return buildCreditAccountRespExtend(req.getUid(), resp.getCreditLimitAmount(), resp.getCreditAvailableAmount(),
                            resp.getCreditAvailableAmount(), resp.getCreditEndDt(), resp.getRate(), resp.getAccountStatus()==null?"0":resp.getAccountStatus());
                }
                return buildCreditAccountRespExtend(req.getUid(), 0, 0, 0, null, null, "0");
            }
            return buildCreditAccountRespExtend(req.getUid(), 0, 0, 0, null, null, "");
        }catch (Exception e){
            log.warn("{} getCreditAccountInfoCommon message转换返回类异常,exception:{}", req, e.getMessage());
            return buildCreditAccountRespExtend(req.getUid(), 0, 0, 0, null, null, "");
        }
    }

    @Override
    public CreditInfoMsg queryCreditInfo(CreditInfoDto creditInfoDto) {
        return commonCreditAccountService.queryCreditInfo(creditInfoDto);
    }
    /**
     * build 查询授信账户信息 返回
     *
     * @param uid
     * @param creditLimit
     * @param availLimit
     * @param canLendAmount
     * @param creditEndDate
     * @return
     */
    private CreditAccountRespExtend buildCreditAccountRespExtend(String uid, Integer creditLimit, Integer availLimit, Integer canLendAmount, Date creditEndDate, BigDecimal rate,String accountStatus) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("rate", rate);
        return CreditAccountRespExtend.builder()
                .uid(uid)
                .creditLimit(creditLimit)
                .availableLimit(availLimit)
                .canLendMaxAmount(canLendAmount)
                .creditEndDate(creditEndDate)
                .extraInfo(JSONObject.toJSONString(jsonObject))
                .accountStatus(fundCoreService.changeAccountStatus(accountStatus))
                .build();
    }
    /**
     * build 查询授信账户信息 返回
     *
     * @param uid
     * @param creditLimit
     * @param availLimit
     * @param canLendAmount
     * @param creditEndDate
     * @return
     */
    private CreditAccountResp buildCreditAccountResp(String uid, Integer creditLimit, Integer availLimit, Integer canLendAmount, Date creditEndDate, BigDecimal rate, String creditStatus) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("rate", rate);
        return CreditAccountResp.builder()
                .uid(uid)
                .creditLimit(creditLimit)
                .availableLimit(availLimit)
                .canLendMaxAmount(canLendAmount)
                .creditEndDate(creditEndDate)
                .extraInfo(JSONObject.toJSONString(jsonObject))
                .creditStatus(creditStatus)
                .build();
    }

}
