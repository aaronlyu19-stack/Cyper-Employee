package cn.caijiajia.customercenter.operation.service.close;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import de.danielbechler.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 功能描述：溢缴款注销校验，需校验是否有溢缴款余额
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
@Service
@Slf4j
public class OverPayCheckService implements CloseCheckServiceInterface {

    @Resource
    private AccountBalanceFeignClient accountBalanceFeignClient;

    @Override
    public SystemCheckResult checkClose(String uid) {
        SystemCheckResult checkResult = SystemCheckResult.builder()
                .systemType(getSystemType())
                .build();
        try {
            // 获取还享花溢缴款
            List<GetBalanceResp> balances = accountBalanceFeignClient.listBalances(uid, AccountTypeEnum.DEBIT, null);
            if (Collections.isEmpty(balances)) {
                checkResult.markAsPassed();
                return checkResult;
            }
            if (balances.size() == 1) {
                return generateOverCheckResult(balances, checkResult);
            }
            LogUtil.warn("还享花溢缴款注销校验未通过,存在多条数据", "checkClose", uid, JSON.toJSONString(balances));
            checkResult.markAsNotPassed(null);
        } catch (Exception e) {
            LogUtil.warn("还享花溢缴款注销校验异常", "checkClose", e, uid);
            checkResult.markAsFailed(e);
        }
        return checkResult;
    }

    /**
     * 获取系统类型
     *
     * @return 系统枚举
     */
    @Override
    public InternalCheckSystemEnum getSystemType() {
        return InternalCheckSystemEnum.OVERPAY;
    }

    /**
     * 还享花溢缴款校验
     *
     * @param balances 账户信息
     * @param checkResult 校验结果
     * @return 校验结果
     */
    private SystemCheckResult generateOverCheckResult(List<GetBalanceResp> balances,
                                                      SystemCheckResult checkResult) {
        GetBalanceResp resp = balances.get(0);
        Preconditions.checkState(resp.getBusinessType().equals(BusinessTypeEnum.ENJOY_PAY.name()),
                "严重错误：仅还享花存在溢缴款：%s", resp.getBusinessType());
        Preconditions.checkState(resp.getAccountType() == AccountTypeEnum.DEBIT, "严重错误：账户类型错误：%s",
                resp.getAccountType());
        // 如果溢缴款金额不大于0，则通过校验
        if (resp.getAvailableBalance() <= 0) {
            checkResult.markAsPassed();
            return checkResult;
        }
        CloseCheckDetail detail = CloseCheckDetail.builder()
                .overpayAmount(Long.valueOf(resp.getAvailableBalance()))
                .build();
        LogUtil.info("还享花溢缴款注销校验未通过", "generateOverCheckResult", "checkClose", detail);
        checkResult.markAsNotPassed(detail);
        return checkResult;
    }
}
