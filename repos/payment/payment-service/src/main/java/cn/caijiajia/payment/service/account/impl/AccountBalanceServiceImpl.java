package cn.caijiajia.payment.service.account.impl;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceReq;
import cn.caijiajia.payment.common.resp.CommonResp;
import cn.caijiajia.payment.domain.dto.account.AccountBalanceInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.repository.manager.master.IAccountBalanceInfoRepository;
import cn.caijiajia.payment.service.account.AccountInfoService;
import cn.caijiajia.tradecommon.tradeutil.ObjectCheckUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.MultiKeyMap;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AccountBalanceServiceImpl
 *
 * @author Chongming Zhou
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountBalanceServiceImpl {

    private final AccountInfoService accountInfoService;
    private final IAccountBalanceInfoRepository accountBalanceInfoRepository;


    /**
     * 同步账户余额
     *
     * @param req 账户余额信息请求参数
     * @return 处理结果
     */
    public CommonResp<String> syncAccountBalance(SyncAccountBalanceReq req) {
        // 账户信息缓存
        MultiKeyMap<String, AccountInfoDo> accountInfoMap = new MultiKeyMap<>();

        // 转换为 AccountBalanceInfoDo 结构，用于保存
        List<AccountBalanceInfoDo> balanceInfoDoList = req.getBalanceList()
                .stream()
                .map(e -> {
                    String accountType = e.getAccountType();
                    String bankType = e.getBankType();
                    String accountNo = e.getAccountNo();

                    AccountTypeV2Enum accountTypeEnum = EnumUtils.getEnum(AccountTypeV2Enum.class, accountType);
                    ObjectCheckUtils.requireNotNull(accountTypeEnum, ErrorRspCodeEnum.ACCOUNT_TYPE_ILLEGAL, accountType);

                    // 获取账户信息
                    AccountInfoDo accountInfo = accountInfoService.getAccountInfo(accountInfoMap, bankType, accountNo, accountTypeEnum);

                    // 转换为 AccountBalanceInfoDo 结构
                    return this.convertAccountBalanceInfo(e, accountInfo);
                })
                .collect(Collectors.toList());

        accountBalanceInfoRepository.insertOrUpdateBatchSelect(balanceInfoDoList);
        return CommonResp.simpleSuccess();
    }

    private AccountBalanceInfoDo convertAccountBalanceInfo(SyncAccountBalanceReq.AccountBalance reqBalance,
                                                           AccountInfoDo accountInfo) {

        AccountBalanceInfoDo balanceInfoDO = new AccountBalanceInfoDo();
        balanceInfoDO.setAccountId(accountInfo.getAccountId());
        balanceInfoDO.setAccountBalance(reqBalance.getAccountBalance());
        balanceInfoDO.setAvailableBalance(reqBalance.getAvailableBalance());
        balanceInfoDO.setFrozenBalance(reqBalance.getFrozenBalance());
        balanceInfoDO.setBankTransactionDate(reqBalance.getBankTransactionDate());
        return balanceInfoDO;
    }


}
