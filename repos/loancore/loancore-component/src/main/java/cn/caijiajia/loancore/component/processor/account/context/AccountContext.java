package cn.caijiajia.loancore.component.processor.account.context;

import cn.caijiajia.loancore.component.bo.account.AccountBO;
import cn.caijiajia.loancore.component.bo.account.AccountConfig;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 信贷账户上下文对象基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class AccountContext extends FeeFunctionContext {

    /**
     * 信贷账户业务对象
     */
    private AccountBO account;

    /**
     * 信贷账户配置
     */
    private AccountConfig accountConfig;

}
