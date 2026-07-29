package cn.caijiajia.loancore.component.processor.account.context;

import cn.caijiajia.loancore.common.resp.AccountOpenResp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 信贷账户开户上下文对象基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class AccountOpenContext extends AccountContext {

    /**
     * 结果对象
     */
    private AccountOpenResp result;
}
