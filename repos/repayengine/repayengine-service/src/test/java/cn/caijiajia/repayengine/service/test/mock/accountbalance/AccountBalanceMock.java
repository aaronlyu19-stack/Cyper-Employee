package cn.caijiajia.repayengine.service.test.mock.accountbalance;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.constant.AssetsTypeEnum;
import cn.caijiajia.accountbalance.common.constant.LimitTypeEnum;
import cn.caijiajia.accountbalance.common.resp.BalanceResp;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.accountbalance.feignclient.DebitAccountFeignClient;
import cn.caijiajia.repayengine.util.DateUtil;
import com.google.common.collect.Lists;
import org.mockito.Mockito;

import java.time.LocalDateTime;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/22 18:34
 **/
public class AccountBalanceMock {

    public static void stab(AccountBalanceFeignClient accountbalancefeignclient) {
        Mockito.when(accountbalancefeignclient.listAccountByUid(Mockito.anyString())).thenAnswer(mock -> {
            GetBalanceResp balanceResp = GetBalanceResp.builder()
                    .accountNo("xxxx_xxxx_0000_01")
                    .accountType(AccountTypeEnum.DEBIT)
                    .accountStatus(AccountStatusEnum.ACTIVE)
                    .businessType("ENJOY_PAY")
                    .channel("channel")
                    .availableBalance(100000)
                    .availableLimit(1000000)
                    .limit(1000000)
                    .usedLimit(0)
                    .riskAvailableAcl(0)
                    .riskCreditAcl(0)
                    .customerAvailableAcl(0)
                    .customerCreditAcl(0)
                    .limitType(LimitTypeEnum.CYCLE)
                    .assetsType(AssetsTypeEnum.HEAVY)
                    .build();
            return Lists.newArrayList(balanceResp);
        });

        Mockito.when(accountbalancefeignclient.listBalances(Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(mock -> {
            GetBalanceResp balanceResp = GetBalanceResp.builder().accountNo("xxxx_xxxx_0000_01")
                    .accountType(AccountTypeEnum.DEBIT)
                    .accountStatus(AccountStatusEnum.ACTIVE)
                    .businessType("ENJOY_PAY")
                    .channel("channel")
                    .availableBalance(100000)
                    .availableLimit(1000000)
                    .limit(1000000)
                    .usedLimit(0)
                    .riskAvailableAcl(0)
                    .riskCreditAcl(0)
                    .customerAvailableAcl(0)
                    .customerCreditAcl(0)
                    .limitType(LimitTypeEnum.CYCLE)
                    .assetsType(AssetsTypeEnum.HEAVY)
                    .build();
            return Lists.newArrayList(balanceResp);
        });
    }


    public static void stab(DebitAccountFeignClient debitAccountFeignClient) {
        Mockito.when(debitAccountFeignClient.recharge(Mockito.anyString(), Mockito.any())).thenAnswer(mock -> {
            return BalanceResp.builder().transDate(DateUtil.toDate(LocalDateTime.now())).availableBalance(1000000).build();
        });

    }
}
