package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.AccountChangeBo;
import cn.caijiajia.fundcore.bo.credit.CreditChangeDto;
import cn.caijiajia.fundcore.bo.credit.NotifyCreditChangeDto;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.InputItemSupportEnum;
import cn.caijiajia.fundcore.enums.OperationLogBizTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.AccountChangeService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.InputItemReqResolverService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.credit.AccountLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.credit.LightAssetCreditService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 暂定
 * 0：额度变更
 * 1：调价变更
 * 2：有效期变更
 * <p>
 * Created by huangshimin on 2020-12-11.
 */
@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.ACCOUNT_CHANGE)
public class AdjustPriceNotifyHandler extends DefaultFundgwCallbackHandler<AccountChangeBo> {

    /**
     * 调价
     */
    private static final String CHANGE_RATE = "CHANGE_RATE";

    /**
     * 调额
     */
    private static final String CHANGE_LIMIT = "CHANGE_LIMIT";

    /**
     * 调额
     */
    private static final String CHANGE_RATE_LIMIT = "CHANGE_RATE_LIMIT";

    /**
     * 不管调额、调价都可以通过账户信息查询
     */
    private static final String CHANGE_ACCOUNT_INFO = "CHANGE_ACCOUNT_INFO";

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private AccountChangeService accountChangeService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private InputItemReqResolverService inputItemReqResolverService;
    @Autowired
    private LightAssetCreditService lightAssetCreditService;
    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private AccountLimitQueryService accountLimitQueryService;

    @Override
    protected String handleInternal(FundGwCallbackEvent event) {
        AccountChangeBo accountChangeBo = JSONObject.parseObject(event.getContent(), AccountChangeBo.class);
        log.info("调价返回参数:{}", JSONObject.toJSONString(accountChangeBo));
        // 优先按 applyNo 走 rsv1 查询；rsv1 查不到（或资方未回传 applyNo）再按 customerNo 兜底走 credit_no
        String applyNo = accountChangeBo.getApplyNo();
        String customerNo = accountChangeBo.getCustomerNo();
        if (StringUtils.isBlank(applyNo) && StringUtils.isBlank(customerNo)) {
            log.warn("调价回调 applyNo 与 customerNo 均为空，无法定位 creditInfo, event={}", event.getContent());
            return error(event);
        }
        CreditInfo creditInfo = null;
        if (StringUtils.isNotBlank(applyNo)) {
            creditInfo = creditInfoService.getCreditInfoByRsv1(applyNo);
        }
        if (creditInfo == null && StringUtils.isNotBlank(customerNo)) {
            creditInfo = creditInfoService.getCreditInfoByCreditNo(customerNo);
        }
        if (creditInfo != null) {
            // 首先记录额度变更记录
            recordLimitLog(accountChangeBo, creditInfo);
            // 如果是账户变更
            if (CHANGE_ACCOUNT_INFO.equals(accountChangeBo.getChangeType())) {
                try {
                    // 因为同步调用资方，会出现网络异常，需要将异常捕获
                    accountLimitQueryService.getAccountInfo(creditInfo);
                } catch (Exception e) {
                    log.warn("query account info error.", e);
                }
            }
            // 变更creditInfo表中授信额度、授信有效期等字段
            if (CHANGE_LIMIT.equals(accountChangeBo.getChangeType())) {
                updateCreditLimitAndDate(accountChangeBo, creditInfo);
            }

            if (CHANGE_RATE.equals(accountChangeBo.getChangeType())) {
                updateFundInterestRate(accountChangeBo, creditInfo);
            }
            if (CHANGE_RATE_LIMIT.equals(accountChangeBo.getChangeType())) {
                changeRateOrLimit(accountChangeBo, creditInfo);
            }
            return success(event);
        }
        return error(event);
    }

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, AccountChangeBo result) {
        return null;
    }

    @Override
    public JSONObject buildBody(AccountChangeBo result) {
        return null;
    }

    private void updateCreditLimitAndDate(AccountChangeBo accountChangeBo, CreditInfo creditInfo) {
        creditInfoService.updateCreditLimitByCallBack(accountChangeBo, creditInfo);
        saveCreditChangeLog(creditInfo.getUid(), accountChangeBo.getCurrentLimit(), null);

    }

    private void updateFundInterestRate(AccountChangeBo accountChangeBo, CreditInfo creditInfo) {
        CreditInfoWithBLOBs req = new CreditInfoWithBLOBs();
        req.setId(creditInfo.getId());
        req.setFundInterestRate(accountChangeBo.getChangeAfterRate());
        this.creditInfoService.updateCreditInfoById(req);

        saveRateLog(creditInfo.getUid(), req.getFundInterestRate());
    }

    // TODO 发送了两次消息 待优化 每次更新授信额度，同时也要更新可用额度
    private void changeRateOrLimit(AccountChangeBo changeBo, CreditInfo creditInfo) {
        updateCreditLimitAndDate(changeBo, creditInfo);
        updateFundInterestRate(changeBo, creditInfo);
    }


    /**
     * 在accountChangeLog中记录用户的变更记录
     *
     * @param accountChangeBo
     * @param creditInfo
     */
    private void recordLimitLog(AccountChangeBo accountChangeBo, CreditInfo creditInfo) {

        if (!commonConfigs.getNotDropAccountChangeLog().contains(DbKeyThreadlocalStore.getBankThreadLocal())) {
            accountChangeService.insertAccountChangeLog(accountChangeBo, creditInfo);
        }
        // 用户定价变更，删除缓存记录
        String covertRedisKey = inputItemReqResolverService.covertRedisKey(InputItemSupportEnum.LOAN_INTEREST_RATE.getInputName(), creditInfo.getChannel(), creditInfo.getUid(), creditInfo.getChannel());
        String[] keys = {covertRedisKey};
        redisSerivce.delete(keys);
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
     * 记录授信信息变更操作日志
     *
     * @param uid
     * @param creditLimit
     */
    private void saveCreditChangeLog(String uid, Integer creditLimit, String creditStatus) {
        if (creditLimit == null && StringUtils.isEmpty(creditStatus)) {
            return;
        }
        lightAssetCreditService.saveLogAndNotify(NotifyCreditChangeDto.builder().uid(uid).limit(creditLimit).creditStatus(creditStatus).build());
    }
}
