package cn.caijiajia.payment.service.account.impl;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.common.req.account.SyncAccountTransInfoReq;
import cn.caijiajia.payment.common.resp.CommonResp;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountTransInfoDo;
import cn.caijiajia.payment.repository.manager.master.IAccountTransInfoRepository;
import cn.caijiajia.payment.service.account.AccountInfoService;
import cn.caijiajia.tradecommon.tradeutil.ObjectCheckUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.MultiKeyMap;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * AccountTransInfoServiceImpl
 *
 * @author Chongming Zhou
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountTransInfoServiceImpl {

    private final AccountInfoService accountInfoService;
    private final IAccountTransInfoRepository accountTransInfoRepository;


    /**
     * 同步账户交易明细
     *
     * @param req 请求参数
     * @return 处理结果
     */
    public CommonResp<String> syncAccountTransInfo(SyncAccountTransInfoReq req) {
        // 账户信息缓存
        MultiKeyMap<String, AccountInfoDo> accountInfoMap = new MultiKeyMap<>();

        // 转换为 AccountTransInfoDo 结构，用于保存
        List<AccountTransInfoDo> transInfoDoList = req.getTransInfoList()
                .stream()
                .map(e -> {
                    String accountType = e.getAccountType();
                    String bankType = e.getBankType();
                    String accountNo = e.getAccountNo();

                    AccountTypeV2Enum accountTypeEnum = EnumUtils.getEnum(AccountTypeV2Enum.class, accountType);
                    ObjectCheckUtils.requireNotNull(accountTypeEnum, ErrorRspCodeEnum.ACCOUNT_TYPE_ILLEGAL, accountType);

                    // 获取账户信息
                    AccountInfoDo accountInfo = accountInfoService.getAccountInfo(accountInfoMap, bankType, accountNo, accountTypeEnum);

                    // 查询是否交易明细已存在
                    boolean transInfoExist = this.isTransInfoExist(accountInfo.getAccountId(), e.getBankSerialNumber());
                    if (transInfoExist) {
                        log.info("交易明细已存在！accountId={}, bankSerialNumber={}", accountInfo.getAccountId(), e.getBankSerialNumber());
                        return null;
                    }

                    // 转换为 AccountTransInfoDo 结构
                    return this.convertTransInfo(e, accountInfo);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        accountTransInfoRepository.insertBatchSelect(transInfoDoList);
        return CommonResp.simpleSuccess();
    }

    private boolean isTransInfoExist(String accountId, String transactionSerialNumber) {
        AccountTransInfoDo transInfoDO = accountTransInfoRepository.queryTransInfo(accountId, transactionSerialNumber);
        return transInfoDO != null;
    }

    private AccountTransInfoDo convertTransInfo(SyncAccountTransInfoReq.AccountTransInfo reqTransInfo,
                                                AccountInfoDo accountInfo) {
        LoanTypeEnum loanTypeEnum = EnumUtils.getEnum(LoanTypeEnum.class, reqTransInfo.getLoanType());
        CurrencyEnum currencyEnum = EnumUtils.getEnum(CurrencyEnum.class, reqTransInfo.getCurrency());

        AccountTransInfoDo transInfoDO = new AccountTransInfoDo();
        transInfoDO.setAccountId(accountInfo.getAccountId());
        transInfoDO.setBankTransactionDate(reqTransInfo.getBankTransactionDate());
        transInfoDO.setTransactionSerialNumber(reqTransInfo.getBankSerialNumber());
        transInfoDO.setBankSerialNumber(reqTransInfo.getBankSerialNumber());
        transInfoDO.setLoanType(loanTypeEnum);
        transInfoDO.setIncurredAmount(reqTransInfo.getIncurredAmount());
        transInfoDO.setAccountBalance(reqTransInfo.getAccountBalance());
        transInfoDO.setPurpose(reqTransInfo.getPurpose());
        transInfoDO.setDigest(reqTransInfo.getDigest());
        transInfoDO.setOppositeAccount(reqTransInfo.getOppositeAccount());
        transInfoDO.setOppositeName(reqTransInfo.getOppositeName());
        transInfoDO.setOppositeOpeningBank(reqTransInfo.getOppositeOpeningBank());
//        transInfoDO.setValueDate(reqTransInfo.get);
        transInfoDO.setTransactionCode(reqTransInfo.getTransactionCode());
        transInfoDO.setCurrency(currencyEnum);
        return transInfoDO;
    }

}
