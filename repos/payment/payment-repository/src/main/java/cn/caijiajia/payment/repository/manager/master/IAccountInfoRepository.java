package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountInfoPageableDo;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface IAccountInfoRepository {

    int insertSelective(AccountInfoDo accountInfoDo);

    int updateByPrimaryKeySelective(AccountInfoDo accountInfoDo);

    AccountInfoDo getByUKAccountTypeNo(AccountTypeV2Enum accountType, String bankType, String accountNo);

    List<AccountInfoDo> listByAccountBankType(AccountTypeV2Enum accountType, List<String> bankTypeList, String bankCardNo);

    AccountInfoDo getByUKAccountId(String accountId);

    /**
     * 分页查询账户信息
     * @param queryParam 查询条件
     * @return 账户信息分页结果
     */
    PageInfo<AccountInfoDo> listAccountInfoPage(AccountInfoPageableDo queryParam);

    /**
     * 根据账户类型和账户号查询账户信息
     *
     * @param accountType 账户类型
     * @param accountNo   账户号
     *
     * @return 账户信息列表
     */
    List<AccountInfoDo> listAccountInfo(AccountTypeV2Enum accountType, String accountNo);

}
