package cn.caijiajia.customercenter.operation.service.closecheck;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.customercenter.base.util.PriceFormatUtils;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 功能描述：溢缴款注销校验
 *
 * @author 刘豪
 * @date 2024/5/24 15:29
 */
@Service
@Slf4j
public class OverPaymentCheckService extends CheckService {

    public static final String DATA_SOURCE_NAME = "账户查询 - 溢缴款";
    public static final String NO_OVER_PAYMENT_REASON = "无溢缴款";
    public static final String OVER_PAYMENT_IS_NULL_REASON = "无溢缴款：返回结果为空";
    public static final String PATH = "/accountbalance/balances";
    @Resource
    private AccountBalanceFeignClient accountBalanceFeignClient;

    @Override
    public CustomerCloseAuditReport checkClose(String uid) {

        CustomerCloseAuditReport auditReport = CustomerCloseAuditReport.builder()
                .stepName(CloseCheckTypeEnum.OVER_PAYMENT.getDesc())
                .stepType(CloseCheckTypeEnum.OVER_PAYMENT.name())
                .customerUid(uid)
                .dataSource(PATH)
                .build();

        try {
            List<GetBalanceResp> balances = getAccountInfo(uid);

            if (balances == null) {
                log.warn("{} - 返回结果为空 - {}", DATA_SOURCE_NAME, uid);
                auditReport.setAuditFlag(true);
                auditReport.setAuditReason(OVER_PAYMENT_IS_NULL_REASON);
                return auditReport;

            }
            if (balances.isEmpty()) {
                auditReport.setAuditFlag(true);
                auditReport.setAuditReason(NO_OVER_PAYMENT_REASON);
                return auditReport;
            }
            if (balances.size() == 1) {
                return generateOverPaymentReport(balances, auditReport);

            }
            log.error("{} - 返回多条结果 - 可能存在脏数据 - {} - {}", DATA_SOURCE_NAME, uid, JSON.toJSONString(balances));
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(true);
            auditReport.setAuditReason("返回多条结果，可能存在脏数据");

        } catch (Exception e) {
            log.warn("用户注销 - 失败 - uid: {} - 原因: {}", uid, e.getMessage(), e);
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(true);
            auditReport.setAuditReason(e.getMessage());
        }

        return auditReport;
    }

    private CustomerCloseAuditReport generateOverPaymentReport(List<GetBalanceResp> balances,
                                                               CustomerCloseAuditReport auditReport) {
        GetBalanceResp resp = balances.get(0);
        Preconditions.checkState(resp.getBusinessType().equals(BusinessTypeEnum.ENJOY_PAY.name()),
                "严重错误：仅还享花存在溢缴款：%s", resp.getBusinessType());
        Preconditions.checkState(resp.getAccountType() == AccountTypeEnum.DEBIT, "严重错误：账户类型错误：%s",
                resp.getAccountType());

        if (resp.getAvailableBalance() > 0) {
            auditReport.setAuditFlag(false);
            auditReport.setSkipAuditFlag(true);
            auditReport.setAuditReason(String.format("存在溢缴款: %s 元",
                    PriceFormatUtils.getStringFormatValue(resp.getAvailableBalance(), true)));
        } else {
            if (isEnabled("users:tickets:cancellation:v2:overpayment_check:strict_mode")) {
                auditReport.setAuditFlag(false);
                auditReport.setSkipAuditFlag(true);
                auditReport.setAuditReason("查无溢缴款，但未确认冻结情况");
            } else {
                auditReport.setAuditFlag(true);
                auditReport.setAuditReason("无溢缴款");
            }
        }
        return auditReport;
    }


    /**
     * 获取账户信息
     *
     * @param uid 用户ID
     * @return 账户信息
     */
    private List<GetBalanceResp> getAccountInfo(String uid) {
        List<GetBalanceResp> balances = null;

        try {
            balances = accountBalanceFeignClient.listBalances(uid, AccountTypeEnum.DEBIT, null);
            // 经组织产品、信贷开发讨论确认，溢缴款目前仅还享花存在该款项。且还享花能查出的溢缴款最多就一条记录。
        } catch (Exception e) {
            log.warn("{} - 请求失败 - {}", DATA_SOURCE_NAME, uid, e);
            Preconditions.checkState(false, "%s - 请求失败", DATA_SOURCE_NAME);
        }
        if (balances == null) {
            log.warn("{} - 返回结果为空 - {}", DATA_SOURCE_NAME, uid);
        }
        return balances;
    }
}
