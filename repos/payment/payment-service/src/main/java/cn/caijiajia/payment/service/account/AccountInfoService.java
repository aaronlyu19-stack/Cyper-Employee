package cn.caijiajia.payment.service.account;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.MultiKeyMap;

import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.AccountStatusEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.domain.bo.account.QueryAccountDataInput;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import cn.caijiajia.sequence.client.SequenceClient;

/**
 * AccountInfoService
 *
 * @author Chongming Zhou
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountInfoService {

    private final SequenceClient sequenceClient;
    private final IAccountInfoRepository accountInfoRepository;


    /**
     * 获取账户信息（带缓存）
     *
     * @param accountInfoMap  账户信息缓存集合
     * @param bankType        银行编码
     * @param accountNo       银行账号
     * @param accountTypeEnum 账户类型
     * @return 账户信息
     */
    public AccountInfoDo getAccountInfo(MultiKeyMap<String, AccountInfoDo> accountInfoMap,
                                        String bankType,
                                        String accountNo,
                                        AccountTypeV2Enum accountTypeEnum) {

        AccountInfoDo accountInfoDO = accountInfoMap.get(accountTypeEnum.name(), bankType, accountNo);
        if (accountInfoDO == null) {
            QueryAccountDataInput input = new QueryAccountDataInput();
            input.setAccountNo(accountNo);
            input.setAccountType(accountTypeEnum);
            input.setBankType(bankType);
            accountInfoDO = this.refreshAccountInfo(input);

            accountInfoMap.put(accountTypeEnum.name(), bankType, accountNo, accountInfoDO);
        }

        return accountInfoDO;
    }

    /**
     * 刷新账户信息, 如无用户信息则创建，无效账户则更新状态，有效状态直接返回
     *
     * @param input 入参
     * @return 账户信息
     */
    public AccountInfoDo refreshAccountInfo(QueryAccountDataInput input) {
        // select
        AccountInfoDo accountInfoDo = accountInfoRepository.getByUKAccountTypeNo(
                input.getAccountType(), input.getBankType(), input.getAccountNo());

        if (Objects.isNull(accountInfoDo)) {
            AccountInfoDo recordAccountInfoDo = AccountInfoDo.initAccountInfoDo(input);
            String accountId = this.generateNewAccountId(recordAccountInfoDo.getAccountType());
            recordAccountInfoDo.setAccountId(accountId);
            accountInfoRepository.insertSelective(recordAccountInfoDo);
            return recordAccountInfoDo;
        }

        if (AccountStatusEnum.CANCEL.getCode().equals(accountInfoDo.getAccountStatus())) {
            // 销户状态，更新账户状态
            AccountInfoDo recordAccountInfoDo = AccountInfoDo.builder()
                    .id(accountInfoDo.getId())
                    .accountStatus(AccountStatusEnum.NORMAL.getCode())
                    .build();
            if (accountInfoRepository.updateByPrimaryKeySelective(recordAccountInfoDo) > 0) {
                accountInfoDo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());
            }
        }

        return accountInfoDo;
    }

    /**
     * 获取账户信息列表
     *
     * @param input 入参
     *
     * @return 账户信息
     */
    public List<AccountInfoDo> listAccountInfo(QueryAccountDataInput input) {
        return accountInfoRepository.listAccountInfo(input.getAccountType(), input.getAccountNo());
    }

    private String generateNewAccountId(AccountTypeV2Enum accountTypeEnum) {
        long seqNum = sequenceClient.getNormalSeqNum(PaymentConstants.ACCOUNT_INFO_ACCOUNT_ID_SERIAL_SEQ_KEY);
        return accountTypeEnum.getAccountIdPre() + "_" + seqNum;
    }

}
