package cn.caijiajia.fundcore.service.focusloan;

import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.credit.CustomerLimitGroupLevelInfo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.riskaccountengine.ObtainLimitService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 小贷查询额度相关封装类，小贷查询额度都从这边获取
 *
 * @author 黄士民
 * @date 2024/10/14 13:59
 */
@Slf4j
@Service
public class FocusLoanXdCreditLimitService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ObtainLimitService obtainLimitService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private Configs configs;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;


    /**
     * 根据产品查询小贷授信额度信息
     *
     * @param openId  小贷uid
     * @param product 产品
     * @return
     */
    public AccountInfoResp queryCreditLimit(String openId, String product) {
        JSONObject dataJson = new JSONObject();
        // 小贷uid
        dataJson.put("openId", openId);
        // 产品
        dataJson.put("product", product);
        return fundGatewayAdaptor.sendMsg(BankEnum.FOCUS_LOAN_XD.name()
                , TransCodeEnum.LIMIT_QUERY,
                JSONObject.toJSONString(dataJson),
                AccountInfoResp.class);
    }

    /**
     * 从还呗额度系统获取客户额度信息， 获取多个业务类型的额度
     *
     * @param uid     用户uid
     * @param bizType 业务类型
     * @return 返回额度明细
     */
    public List<CustomerLimitGroupLevelInfo> queryCustomerLimitGroupLevelInfoList(String uid, String bizType) {
        return obtainLimitService.queryCustomerLimit(uid, bizType);
    }

    /**
     * 从还呗额度系统获取客户额度信息, 只获取一条
     *
     * @param uid     用户uid
     * @param bizType 业务类型
     * @return 返回额度明细
     */
    public CustomerLimitGroupLevelInfo queryCustomerLimitGroupLevelInfo(String uid, String bizType) {
        return obtainLimitService.queryCustomerLimitGroupLevelInfo(uid, bizType);
    }

    /**
     * 根据授信表的共享组获取额度信息，体系化取数用到
     *
     * @param uid     用户uid
     * @param shareGroup 共享组
     * @return 返回额度明细
     */
    public CustomerLimitGroupLevelInfo queryCustomerLimitGroupLevelInfoByShareGroup(String uid, String shareGroup) {
        return obtainLimitService.queryCustomerLimitGroupLevelInfo(uid, "1".equals(shareGroup) ? BusinessTypeEnum.CASH.name() : BusinessTypeEnum.ENJOY_PAY.name());
    }

    /**
     * REQ-34370: 小贷在贷余额超限校验（含灰度开关判断）
     * 校验逻辑：已用额度(approveAmount - availAmount) + 本次借款金额 > 阈值 则返回失败结果
     *
     * @param bank        资方渠道
     * @param uid         用户ID
     * @param assetId     资产ID
     * @param accountInfo 额度查询结果
     * @param lendAmount  本次借款金额（单位：分）
     * @return 超限时返回 QuotaHandleResult(FAIL)，未超限或灰度未开启时返回 null
     */
    public QuotaHandleResult checkXdLendBalanceExceed(String bank, String uid, String assetId,
                                                       AccountInfoResp accountInfo, int lendAmount) {
        if (!standardGrayChecker.support(StandardBusinessTypeEnum.XD_LEND_BALANCE_CHECK.name(),
                bank, uid, assetId)) {
            return null;
        }
        Integer lendBalanceThreshold = Optional.ofNullable(bankInfoConfigs.getBankInfoConfig())
                .map(m -> m.get(bank))
                .map(BankInfoConfig::getLendBalanceThreshold)
                .orElse(20000000);
        Integer approveAmount = Optional.ofNullable(accountInfo.getApproveAmount()).orElse(0);
        Integer availAmount = Optional.ofNullable(accountInfo.getAvailAmount()).orElse(0);
        int usedAmount = approveAmount - availAmount;
        int totalAfterLend = usedAmount + lendAmount;

        if (totalAfterLend > lendBalanceThreshold) {
            log.info("[XdLendBalanceCheck] 小贷在贷余额超限, uid={}, bank={}, usedAmount={}, "
                            + "lendAmount={}, totalAfterLend={}, threshold={}",
                    uid, bank, usedAmount, lendAmount, totalAfterLend, lendBalanceThreshold);
            return QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(String.format("小贷在贷余额超限，在贷%s+本次借款%s=%s，超过阈值%s",
                            MoneyUtil.fen2Yuan(usedAmount),
                            MoneyUtil.fen2Yuan(lendAmount),
                            MoneyUtil.fen2Yuan(totalAfterLend),
                            MoneyUtil.fen2Yuan(lendBalanceThreshold)))
                    .retCode("XD_BALANCE_EXCEED_001")
                    .build();
        }
        return null;
    }
}
