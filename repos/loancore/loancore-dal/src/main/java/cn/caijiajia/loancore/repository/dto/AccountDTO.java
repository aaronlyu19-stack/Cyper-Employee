package cn.caijiajia.loancore.repository.dto;

import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/22.
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class AccountDTO {

    private AccountDO account;

    private AccountConfigDO accountConfig;

    private List<AccountMappingDO> accountMappingList;

}
