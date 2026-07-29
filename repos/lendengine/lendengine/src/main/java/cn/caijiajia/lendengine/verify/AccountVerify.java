package cn.caijiajia.lendengine.verify;

import cn.caijiajia.accounts.common.constant.OrderStatus;
import cn.caijiajia.accounts.common.resp.AccountsResp;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.account.AccountClient;
import cn.caijiajia.lendengine.verify.bo.VerifyResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 账户校验
 *
 * @author 付晓飞
 * @date 2023/6/1 2:54 下午
 */
@Slf4j
@Service
public class AccountVerify {

    @Autowired
    private AccountClient accountClient;

    /**
     * 降额借款账户校验
     *
     * @param uid              uid
     * @param accountType      账户类型
     * @param bizSerial        流水号（loanlifetoken）
     * @param reduceLendAmount 降额后借款金额
     * @param applyPrincipal   申请金额
     * @return 校验结果
     */
    public VerifyResult reduceLendAccountVerify(String uid, String accountType, String bizSerial, long reduceLendAmount, long applyPrincipal) {
        Map<String, String> data = new HashMap<>(2);
        data.put(AccountClient.REDUCE_LEND_ACTUAL_LEND_AMOUNT_KEY, String.valueOf(reduceLendAmount));
        data.put(AccountClient.REDUCE_LEND_APPLY_PRINCIPAL_KEY, String.valueOf(applyPrincipal));
        AccountsResp accountsResp = accountClient.batchValidateTrade(uid, accountType, bizSerial, AccountClient.REDUCE_LEND_AMOUNT_BIZ_CODE, data);
        if (!OrderStatus.SUCCESS.name().equals(accountsResp.getOrderStatus())) {
            LELog.warn(log, null, () -> LogPayLoad.of("账户校验异常", accountsResp));
            return VerifyResult.fail(accountsResp.getErrMsg());
        }
        return VerifyResult.success();
    }

}
