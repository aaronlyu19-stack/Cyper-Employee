package cn.caijiajia.customercenter.operation.service.maskRule;

/**
 * 功能描述：脱敏规则接口
 *
 * @Author zhaomengbin
 * @since 2023/6/25
 **/
public interface IRule {
    /**
     * 执行脱敏算法
     *
     * @param input 输入
     * @return 脱敏结果
     */
    String execute(String input);
}
