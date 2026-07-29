package cn.caijiajia.channelcoreapi.service.riskaccount;

import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.hutool.core.date.LocalDateTimeUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.channelcoreapi.constants.ResponseEnum.*;

/**
 * 额度账户校验相关接口
 *
 * @author liuchenglong
 * @date 2025-02-25 14:17
 */
@Service("apiRiskAccountCheckService")
public class RiskAccountCheckService {

    @Autowired
    private RiskAccountService riskAccountService;

    /**
     * 检查账户状态
     *
     * @param riskAccountLimit 账户信息
     * @return 校验结果
     */
    public RiskAccountCheckResultBO checkRiskAccount(RiskAccountLimitBO riskAccountLimit) {
        if (riskAccountLimit == null
                || Objects.equals(riskAccountLimit.getAccountStatus(), AccountStatus.INACTIVE)
                || Objects.equals(riskAccountLimit.getAccountStatus(), AccountStatus.FROZEN)) {
            // 账户被冻结
            return RiskAccountCheckResultBO.notPass(CREDIT_ACCOUNT_FROZEN);
        }
        if (CollectionUtils.isNotEmpty(riskAccountLimit.getBlockCodeList())) {
            // 账户被管制
            Date date = riskAccountLimit.getBlockCodeList().stream()
                    .map(RiskAccountBlockCodeBO::getExpireDate)
                    .max(Comparator.comparing(Date::getTime))
                    .orElse(null);
            return RiskAccountCheckResultBO.notPass(CREDIT_ACCOUNT_BLOCKED).setBlockExpireTime(LocalDateTimeUtil.of(date));
        }
        String exceedStatus = Optional.ofNullable(riskAccountLimit.getRiskAccount()).map(RiskAccountBO::getExceedStatus).orElse(null);
        if (StringUtils.isNotBlank(exceedStatus)) {
            // 账户逾期
            return RiskAccountCheckResultBO.notPass(CREDIT_ACCOUNT_HAS_OVERDUE);
        }
        return RiskAccountCheckResultBO.pass();
    }

    /**
     * 检查账户状态
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return 校验结果
     */
    public RiskAccountCheckResultBO checkRiskAccount(String channel, String uid) {
        RiskAccountLimitBO riskAccountLimit = riskAccountService.queryRiskAccountLimit(channel, uid);
        return checkRiskAccount(riskAccountLimit);
    }
}
