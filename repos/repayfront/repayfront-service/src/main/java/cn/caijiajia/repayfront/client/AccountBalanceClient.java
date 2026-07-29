package cn.caijiajia.repayfront.client;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/06/07 18:01
 */
@Service
public class AccountBalanceClient {

    @Autowired
    private AccountBalanceFeignClient accountbalancefeignclient;


    public List<GetBalanceResp> getAccount(String uid, AccountTypeEnum accountType
            , List<String> bizTypeList) {

        List<GetBalanceResp> balanceRespList =
                accountbalancefeignclient.listBalances(uid, accountType, bizTypeList);
        if(CollectionUtils.isEmpty(balanceRespList)){
            Lists.newArrayList();
        }
        return balanceRespList;
    }
}
