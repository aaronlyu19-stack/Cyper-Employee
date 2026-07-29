package cn.caijiajia.payment.client.converter;

import cn.caijiajia.payment.client.wrapper.account.AccountWithdrawRequest;
import cn.caijiajia.payment.client.wrapper.account.ApplyOpenAccountRequest;
import cn.caijiajia.payment.domain.bo.withdraw.AccountWithdrawInfoBo;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * 账户参数映射
 *
 * @author: wuqingwu
 * @create: 2025/05/09 17:18
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = AccountGwMapping.class)
public interface AccountGwMapping {

    AccountGwMapping INSTANCE = Mappers.getMapper(AccountGwMapping.class);

    /**
     * AccountDetailDo 2 ApplyOpenAccountRequest
     *
     * @param accountDetailDo 账户明细
     * @return 开户请求
     */
    ApplyOpenAccountRequest convertApplyOpenAccount(AccountDetailDo accountDetailDo);

    /**
     * AccountWithdrawInfoBo 2 AccountWithdrawRequest
     *
     * @param accountWithdrawInfoBo 提现请求信息
     * @return 提现请求
     */
    AccountWithdrawRequest convertAccountWithdrawRequest(AccountWithdrawInfoBo accountWithdrawInfoBo);
}
