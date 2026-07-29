package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.constant.BalanceLogTypeEnum;
import cn.caijiajia.accountbalance.common.req.UpdateAvailableBalanceReq;
import cn.caijiajia.accountbalance.common.resp.BalanceResp;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.accountbalance.feignclient.DebitAccountFeignClient;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @desc: 获取溢缴款信息
 * @date: 2019-08-22 10:15
 * @author: lizhenjie
 */
@Service
public class AccountClient {

    @Autowired
    private AccountBalanceFeignClient accountbalancefeignclient;
    @Autowired
    private DebitAccountFeignClient debitAccountFeignClient;


    /**
     * 查询用户溢缴款信息
     *
     * @param uid         用户UID
     * @param accountType 账户类型
     * @param bizTypeList 业务类型
     **/
    public List<AccountWrapper> getAccount(String uid, AccountTypeEnum accountType
            , List<String> bizTypeList) {

        List<AccountWrapper> accountWrapperList = Lists.newArrayList();
        List<GetBalanceResp> balanceRespList =
                accountbalancefeignclient.listBalances(uid, accountType, bizTypeList);
        balanceRespList.stream().forEach(balanceResp -> {
            AccountWrapper accountWrapper = AccountWrapper.builder().build();
            BeanUtils.copyProperties(balanceResp, accountWrapper);
            accountWrapperList.add(accountWrapper);
        });
        return accountWrapperList;
    }

    /**
     * 调用 AccountBalance 获取用户溢缴款信息
     *
     * @param uid 用户 UID
     * @return AccountWrapper
     */
    public AccountWrapper getActiveDebitOverPayAccountByUid(String uid) {
        List<AccountWrapper> accountWrapperList = getAccount(uid, AccountTypeEnum.DEBIT, null);
        return accountWrapperList.stream()
                .filter(accountWrapperItem -> accountWrapperItem.getAccountType() == AccountTypeEnum.DEBIT)
                .filter(accountWrapperItem -> ObjectUtils.isEmpty(accountWrapperItem.getAccountStatus()) || AccountStatusEnum.ACTIVE.name().equals(accountWrapperItem.getAccountStatus().name()))
              //  .filter(accountWrapperItem -> accountWrapperItem.getAvailableBalance() > 0)
                .findFirst().orElse(null);
    }

    /**
     * 溢缴款账户充值
     */
    public BalanceResp userRecharge(String accountNo, String accountType, Integer payAmount, String incomeTransSerial) {
        UpdateAvailableBalanceReq balanceReq = UpdateAvailableBalanceReq.builder()
                .accountType(AccountTypeEnum.valueOf(accountType))
                .amount(payAmount)
                .event(BalanceLogTypeEnum.RECHARGE)
                //.limitDeductType(LimitDeductTypeEnum.NORMAL)
                .transSerial(incomeTransSerial)
                .build();
        // recharge接口若返回值 != null 则表示充值成功，null表示充值失败
        return debitAccountFeignClient.recharge(accountNo, balanceReq);
    }

    /**
     * 溢缴款账户支付
     * reture ： true 成功
     */
    public Boolean tryBalance(Integer amount, String payTradeNo, String accountNo, BalanceLogTypeEnum balanceLogTypeEnum){
        try {
            UpdateAvailableBalanceReq updateAvailableBalanceReq = UpdateAvailableBalanceReq.builder()
                    .accountType(AccountTypeEnum.DEBIT)
                    .amount(amount)
                    .event(balanceLogTypeEnum)
                    .transSerial(payTradeNo).build();
            BalanceResp balanceResp = debitAccountFeignClient.tryWithdrawBalance(accountNo,updateAvailableBalanceReq);
            if(Objects.isNull(balanceResp)){
                debitAccountFeignClient.cancelWithdrawBalance(payTradeNo);
                return Boolean.FALSE;
            }
            debitAccountFeignClient.confirmWithdrawBalance(payTradeNo);
            return Boolean.TRUE;
        }catch (Exception e){
            debitAccountFeignClient.cancelWithdrawBalance(payTradeNo);
            return Boolean.FALSE;
        }
    }
}
