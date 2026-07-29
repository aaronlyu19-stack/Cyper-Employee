package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 信贷账户映射表对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/2
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class AccountMappingDO extends BaseDO {

    private String accountId;
    private String productCd;
    private String assetId;
    private String channel;
}
