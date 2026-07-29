package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class AccountLimitQueryService {
    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private LightAssetCreditService lightAssetCreditService;

    @Resource
    private Configs configs;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    CreditAccessService creditAccessService;


    /**
     * 调用资方查询额度信息接口，更新授信额度表并通知额度系统
     * @param creditInfo 授信信息
     * @return AccountInfoResp
     */
    public AccountInfoResp getAccountInfo(CreditInfo creditInfo) {
        AccountInfoResp accountInfoResp = queryFundAccountInfo(creditInfo);
        if (accountInfoResp != null && StatusEnum.SUCCESS == accountInfoResp.getStatus()) {
            Optional.ofNullable(accountInfoResp.getAvailAmount()).ifPresent(availAmount -> {
                CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();
                updateInfo.setId(creditInfo.getId());
                updateInfo.setCreditAvailableLimit(availAmount < 0 ? 0 : availAmount);
                updateInfo.setCreditLimit(accountInfoResp.getApproveAmount());
                Optional.ofNullable(accountInfoResp.getCreditEndDate()).ifPresent(creditEndDate -> {
                    try {
                        String date = DateUtils.dateToString(DateUtils.parseDate(creditEndDate), DateStyle.YYYY_MM_DD);
                        if (StringUtils.isNotEmpty(date)) {
                            updateInfo.setRsv2(date);
                            // 格式统一为 yyyy-MM-dd
                            accountInfoResp.setCreditEndDate(date);
                        }
                    } catch (Exception e) {
                        log.warn("parse creditEndDate error", e);
                    }
                });
                Optional.ofNullable(accountInfoResp.getRespInfo()).ifPresent(respInfo -> updateInfo.setResponseInfo(respInfo));
                // 钱小乐授信额度超上限时盖帽处理
                if (BankEnum.BRQXL.name().equals(creditInfo.getChannel()) || BankEnum.BRFUND.name().equals(creditInfo.getChannel())) {
                    String originResponseInfo = updateInfo.getResponseInfo();
                    if (StringUtils.isBlank(originResponseInfo)) {
                        CreditInfoWithBLOBs originCreditInfo = creditInfoService.queryCreditInfoByIdWithBLOBs(creditInfo.getId());
                        originResponseInfo = originCreditInfo.getResponseInfo();
                    }
                    String updatedResponseInfo = creditInfoService.updateCreditLimitBeforeCapToResponseInfo(
                            creditInfo.getUid(),
                            creditInfo.getChannel(),
                            originResponseInfo,
                            accountInfoResp.getCreditLimitBeforeCap(),
                            accountInfoResp.getCreditAvailableLimitBeforeCap()
                    );
                    updateInfo.setResponseInfo(updatedResponseInfo);
                }
                Optional.ofNullable(accountInfoResp.getAgent()).ifPresent(agent -> updateInfo.setUserType(agent));
                Optional.ofNullable(accountInfoResp.getAccountStatus()).ifPresent(accountStatus -> updateInfo.setAccountStatus(accountStatus));
                // CD2-1049 获取轻资产客户 账户信息
                if (!Optional.ofNullable(accountInfoResp.getAccountStatus()).isPresent()) {
                    Optional.ofNullable(accountInfoResp.getRespInfo()).ifPresent(obj -> Optional.ofNullable(JSONObject.parseObject(obj).get("acctStatus")).ifPresent(acctStatus -> updateInfo.setAccountStatus(acctStatus.toString())));
                }
                Optional.ofNullable(accountInfoResp.getFundInterestRate()).ifPresent(fundInterestRate -> updateInfo.setFundInterestRate(fundInterestRate));

                // 对应简易业务配置中的fundcore_credit_status_denied_code配置，如果返回的retCode在配置中，则将授信状态更新为DENIED
                if (MapUtils.isNotEmpty(configs.getCreditStatusDeniedCode()) && CollectionUtils.isNotEmpty(configs.getCreditStatusDeniedCode().get(creditInfo.getChannel()))) {
                    List<String> deniedCodeList = configs.getCreditStatusDeniedCode().get(creditInfo.getChannel());
                    if (StringUtils.isNotBlank(accountInfoResp.getRetCode()) && deniedCodeList.contains(accountInfoResp.getRetCode())) {
                        log.info("[{}]资方的授信状态更新为DENIED deniedCodeList=[{}]", creditInfo.getChannel(), JSON.toJSONString(deniedCodeList));
                        updateInfo.setCreditStatus(CreditStatusEnum.DENIED.name());
                        creditInfo.setCreditStatus(CreditStatusEnum.DENIED.name());
                    }
                }

                // 临时额度信息
//                Optional.ofNullable(accountInfoResp.getTemporaryTotalLimit()).ifPresent(updateInfo::setTemporaryTotalLimit);
//                Optional.ofNullable(accountInfoResp.getTemporaryAvailableLimit()).ifPresent(updateInfo::setTemporaryAvailableLimit);
//                Optional.ofNullable(accountInfoResp.getTemporaryDueDate()).ifPresent(dueDate -> updateInfo.setTemporaryDueDate(DateUtils.stringToDate(dueDate)));

                creditInfoService.updateByPrimaryKeySelective(updateInfo);

                try {
                    lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder()
                            .fundInterestRate(updateInfo.getFundInterestRate())
                            .limit(updateInfo.getCreditLimit())
                            .availableLimit(updateInfo.getCreditAvailableLimit())
                            .accountStatus(AccountStatusEnum.accountCode2Enum(updateInfo.getAccountStatus()))
                            .creditStatus(updateInfo.getCreditStatus())
                            .uid(creditInfo.getUid())
                            .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                            .shareGroup(creditInfo.getShareGroup())
                            .creditEffectiveDate(updateInfo.getRsv2())
//                            .temporaryTotalLimit(updateInfo.getTemporaryTotalLimit())
//                            .temporaryAvailableLimit(updateInfo.getTemporaryAvailableLimit())
//                            .temporaryDueDate(updateInfo.getTemporaryDueDate())

                            .build());
                } catch (Exception e) {
                    log.warn(":{}添加客户信息变更记录异常", creditInfo.getUid(), e);
                }
            });
            return accountInfoResp;
        }
        log.warn("bank={},查询用户额度失败,uid={}, 异常原因:{}", creditInfo.getChannel(), creditInfo.getUid(), Optional.ofNullable(accountInfoResp).map(AccountInfoResp::getRetMsg).orElse("返回为空"));
        throw CommonExceptionFactory.systemException;
    }

    /**
     * 调用资方的额度查询（账户汇总信息查询）接口，获取资方账户状态及授信额度相关信息
     * @param creditInfo 资方授信返回的信息
     * @return AccountInfoResp
     */
    public AccountInfoResp queryFundAccountInfo(CreditInfo creditInfo) {
        JSONObject obtainData = obtainDataService.obtainDate(DbKeyThreadlocalStore.getBankThreadLocal(), ObtainTypeEnum.LIMIT_QUERY, creditInfo);
        JSONObject dataJson = new JSONObject();
        if (BankEnum.JDGOLDBAR.name().equals(creditInfo.getChannel())) {
            CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(creditInfo.getUid(), creditInfo.getChannel());
            dataJson.put(GwParamKeyConstant.APPLY_NO, creditPreInfo == null ? "" : creditPreInfo.getApplyNo());
        }
        //宜享花在授信无客户信息的时候无需调用资方额度查询了,资方额度查询需要授信返回的客户信息
        if (BankEnum.YXHFUND.name().equals(creditInfo.getChannel()) && StringUtils.isEmpty(creditInfo.getCreditNo())){
            return null;
        }

        dataJson.put(GwParamKeyConstant.UID,creditInfo.getUid());
        dataJson.put(GwParamKeyConstant.CREDIT_INFO, JSON.toJSONString(creditInfo));
        dataJson.put(GwParamKeyConstant.DATA, obtainData);
        return fundGatewayAdaptor.sendMsg(creditInfo.getChannel(), TransCodeEnum.LIMIT_QUERY, JSON.toJSONString(dataJson), AccountInfoResp.class);
    }

}
