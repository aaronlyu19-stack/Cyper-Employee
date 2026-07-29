package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleStatusEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * 账户交易明细导入规则配置 持久层
 */
public interface IAccountTransInfoImportRuleConfigRepository {

    /**
     * 批量新增规则配置
     *
     * @param accountTransInfoImportRuleConfigDoList
     * @return
     */
    int batchInsert(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList);

    /**
     * 批量更新规则配置
     *
     * @param accountTransInfoImportRuleConfigDoList
     * @return
     */
    int batchUpdateByRuleTypeBankCodeKeySelective(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList);

    /**
     * 更新审批状态
     *
     * @param ruleTypeEnum
     * @param bankCodeList
     * @param accountTransInfoImportRuleStatusEnum 审批状态
     * @return
     */
    int updateApprovingStatusByRuleTypeBankCodeKey(AccountTransInfoImportRuleTypeEnum ruleTypeEnum, List<String> bankCodeList, AccountTransInfoImportRuleStatusEnum accountTransInfoImportRuleStatusEnum);

    AccountTransInfoImportRuleConfigDo getUkRuleTypeRuleId(AccountTransInfoImportRuleTypeEnum ruleType, String ruleId);

    /**
     * 查询导入规则详情
     *
     * @param ruleType   规则类型
     * @param bankCode   银行编码
     * @param statusEnum 状态
     * @return
     */
    AccountTransInfoImportRuleConfigDo getUkRuleTypeBankCode(AccountTransInfoImportRuleTypeEnum ruleType, String bankCode, AccountTransInfoImportRuleStatusEnum statusEnum);

    /**
     * 分页查询规则配置
     *
     * @param ruleType     规则类型
     * @param bankCodeList 银行编码列表
     * @param ruleIdList   规则id列表 可选
     * @param statusEnum   状态
     * @param pageNum      当前页码
     * @param pageSize     每页大小
     * @return
     */
    PageInfo<AccountTransInfoImportRuleConfigDo> listByBankCodeOrRuleIdStatus(AccountTransInfoImportRuleTypeEnum ruleType, List<String> bankCodeList, List<String> ruleIdList, AccountTransInfoImportRuleStatusEnum statusEnum, Integer pageNum, Integer pageSize);

    /**
     * 查询所有账号信息
     *
     * @param ruleTypeEnum 规则类型
     * @return
     */
    List<AccountTransInfoImportRuleConfigDo> listAllBankInfo(AccountTransInfoImportRuleTypeEnum ruleTypeEnum, AccountTransInfoImportRuleStatusEnum statusEnum);
}
