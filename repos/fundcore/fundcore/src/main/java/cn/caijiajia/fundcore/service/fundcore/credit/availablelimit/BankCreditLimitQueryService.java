package cn.caijiajia.fundcore.service.fundcore.credit.availablelimit;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.CreditLimitBo;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.AccountStatusEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 资方有额度查询接口，查资方接口更新可用额度，以资方为准
 * 如资方有冻结状态时，可用额度在冻结状态可能会是0，后续没有通知恢复方式，要注意
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.ZYXJBANK, supportBanks = {BankEnum.MIBANK, BankEnum.PSBCXJ, BankEnum.QHJT, BankEnum.TCQZC, BankEnum.FENQILEFUND, BankEnum.SGFQ, BankEnum.JRFUND, BankEnum.PPDAIFUND,
        BankEnum.WLSKFUND, BankEnum.HBXJBANK, BankEnum.SMYFUND, BankEnum.DUXIAOMAN,
        BankEnum.ORANGEFUND, BankEnum.CREDITFLY, BankEnum.JDGOLDBAR, BankEnum.XYFUND, BankEnum.XYFUNDV2, BankEnum.MEIZHOUBANK,
        BankEnum.RIZHAOBANK, BankEnum.XHQB, BankEnum.CQRCB, BankEnum.YXHFUND,BankEnum.NYCFC,BankEnum.MZXWDBANK,BankEnum.QMQB,BankEnum.HXHFUND,
        BankEnum.BRQXL,BankEnum.BRFUND,BankEnum.HAOFENQI,BankEnum.HLFUND,BankEnum.YINGXIAOHUA,BankEnum.HAIERGXJ,BankEnum.XHYFUND,BankEnum.GOMEFUND,
        BankEnum.ZHONGANDAI,BankEnum.XIAOHUIFU,BankEnum.LXJFUND,BankEnum.SMYFUNDV2})
public class BankCreditLimitQueryService implements ICreditLimitService {
    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private LightAssetCreditService lightAssetCreditService;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public CreditLimitBo getCreditLimit(String bank, String uid, BigDecimal amount, String assetId) {

        CreditInfo creditInfo = this.creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());

        if (null == creditInfo) {
            return null;
        }
        AccountInfoResp accountInfoResp = getAccountInfo(creditInfo);

        if (null == accountInfoResp) {
            return null;
        }

        if (fundConfigService.ifLightAsset(bank, assetId)) {
            this.syncFundAccountInfo(accountInfoResp, creditInfo, uid, bank, assetId);
        }

        return CreditLimitBo.builder()
                .creditAvailableLimit(new BigDecimal(accountInfoResp.getAvailAmount()))
                .creditLimit(new BigDecimal(accountInfoResp.getApproveAmount()))
                .build();
    }

    /**
     * 获取授信额度
     *
     * @param creditInfo
     * @return
     */
    public AccountInfoResp getAccountInfo(CreditInfo creditInfo) {
        AccountInfoResp accountInfoResp;
        JSONObject obtainData = obtainDataService.obtainDate(DbKeyThreadlocalStore.getBankThreadLocal(), ObtainTypeEnum.LIMIT_QUERY, creditInfo);
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, creditInfo.getUid());
        dataJson.put(GwParamKeyConstant.CREDIT_INFO, JSONObject.toJSONString(creditInfo));
        dataJson.put(GwParamKeyConstant.DATA, obtainData);
        accountInfoResp = fundGatewayAdaptor.sendMsg(creditInfo.getChannel(), TransCodeEnum.LIMIT_QUERY, JSONObject.toJSONString(dataJson), AccountInfoResp.class);
        if (accountInfoResp != null && StatusEnum.SUCCESS == accountInfoResp.getStatus()) {
            return accountInfoResp;
        }
        log.warn("bank={},查询用户额度失败,uid={}, 异常原因:{}", creditInfo.getChannel(), creditInfo.getUid(), Optional.ofNullable(accountInfoResp).map(AccountInfoResp::getRetMsg).orElse("返回为空"));
        throw CommonExceptionFactory.systemException;
    }

    @Override
    public void availableLimitRecovery(String bank, String uid, BigDecimal amount, String assetId) {
        CreditLimitBo creditLimitBo = getCreditLimit(bank, uid, amount, assetId);
        if (null == creditLimitBo) {
            return;
        }
        BigDecimal availableLimit = creditLimitBo.getCreditAvailableLimit();

        CreditInfo creditInfo = creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());

        if (null == creditInfo) {
            return;
        }
        if (null == availableLimit ||
                availableLimit.compareTo(BigDecimal.ZERO) < 0 ||
                availableLimit.compareTo(BigDecimal.valueOf(creditInfo.getCreditLimit())) > 0) {
            return;
        }
        this.creditInfoService.updateCreditAmount(creditInfo.getId(), availableLimit, creditLimitBo.getCreditLimit());

        try {
            lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder()
                    .uid(uid)
                    .bank(bank)
                    .assetId(assetId)
                    .availableLimit(availableLimit.intValue())
                    .limit(creditLimitBo.getCreditLimit().intValue())
                    .build());
        } catch (Exception e) {
            log.warn("{}轻资产更新额度异常", uid, e);
        }

    }

    @Override
    public void availableLimitDraw(String bank, String uid, BigDecimal amount, String assetId) {
        availableLimitRecovery(bank, uid, amount, assetId);
    }

    @Override
    public void availableLimitRefresh(String bank, String uid, BigDecimal amount, String assetId) {
        availableLimitRecovery(bank, uid, amount, assetId);
    }

    /**
     * 资方返回的账户汇总信息同步更新到授信表
     * @param accountInfoResp 资方返回的账户汇总信息
     * @param creditInfo 原授信信息
     * @param uid 用户id
     * @param bank 资方
     * @param assetId 资金包
     */
    private void syncFundAccountInfo(AccountInfoResp accountInfoResp, CreditInfo creditInfo, String uid, String bank, String assetId) {
        CreditInfoWithBLOBs updateInfo = buildUpdateCreditInfo(accountInfoResp);
        // 钱小乐授信额度超上限时盖帽处理
        if (BankEnum.BRQXL.name().equals(creditInfo.getChannel()) || BankEnum.BRFUND.name().equals(creditInfo.getChannel())) {
            CreditInfoWithBLOBs originCreditInfo = creditInfoService.queryCreditInfoByIdWithBLOBs(creditInfo.getId());
            String updatedResponseInfo = creditInfoService.updateCreditLimitBeforeCapToResponseInfo(
                    creditInfo.getUid(),
                    creditInfo.getChannel(),
                    originCreditInfo.getResponseInfo(),
                    accountInfoResp.getCreditLimitBeforeCap(),
                    accountInfoResp.getCreditAvailableLimitBeforeCap()
            );
            updateInfo.setResponseInfo(updatedResponseInfo);
        }
        updateInfo.setId(creditInfo.getId());
        creditInfoService.updateByPrimaryKeySelective(updateInfo);
        lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder()
                .uid(uid)
                .bank(bank)
                .assetId(assetId)
                .availableLimit(updateInfo.getCreditAvailableLimit())
                .limit(updateInfo.getCreditLimit())
                .accountStatus(AccountStatusEnum.accountCode2Enum(updateInfo.getAccountStatus()))
                .fundInterestRate(updateInfo.getFundInterestRate())
                .creditEffectiveDate(updateInfo.getRsv2())
                .build());
    }

    /**
     * 从资方返回的账户汇总信息构造要更新的授信信息
     * @param accountInfoResp AccountInfoResp 资方返回的账户汇总信息
     * @return CreditInfoWithBLOBs
     */
    private CreditInfoWithBLOBs buildUpdateCreditInfo(AccountInfoResp accountInfoResp) {
        CreditInfoWithBLOBs updateInfo = new CreditInfoWithBLOBs();

        if (accountInfoResp == null) {
            return updateInfo;
        }
        // 账户状态
        updateInfo.setAccountStatus(accountInfoResp.getAccountStatus());
        if (!Optional.ofNullable(accountInfoResp.getAccountStatus()).isPresent()) {
            Optional.ofNullable(accountInfoResp.getRespInfo()).flatMap(
                    obj -> Optional.ofNullable(JSON.parseObject(obj).get("acctStatus"))).ifPresent(acctStatus -> updateInfo.setAccountStatus(acctStatus.toString()));
        }
        // 年利率
        updateInfo.setFundInterestRate(accountInfoResp.getFundInterestRate());
        // 授信额度
        updateInfo.setCreditLimit(accountInfoResp.getApproveAmount());
        // 可用额度
        Integer availAmount = accountInfoResp.getAvailAmount();
        if (availAmount != null) {
            availAmount = availAmount < 0 ? 0 : availAmount;
        }
        updateInfo.setCreditAvailableLimit(availAmount);
        // 授信结束日期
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
        return updateInfo;
    }
}
