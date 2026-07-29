package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.enums.AccountFileType;
import cn.caijiajia.payment.domain.dto.account.AccountFileDo;

import java.util.List;
import java.util.stream.Stream;

/**
 * 账户文件
 *
 * @author: wuqingwu
 * @create: 2025/05/07 19:51
 */
public interface IAccountFileRepository {
    int insertSelective(AccountFileDo build);

    List<AccountFileDo> queryByAccountIdAndType(String accountId, List<AccountFileType> asList);

    int updFileByFileNo(AccountFileDo build);

    int updFilesByFileNo(List<AccountFileDo> updAccountFileDos);
}
