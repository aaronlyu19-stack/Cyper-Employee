package cn.caijiajia.channelcoreapi.integration;

import cn.caijiajia.channelcoreapi.constants.SystemOrg;

/**
 * <pre>
 * 调用外部接口-还呗主体基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/6
 */
public abstract class BaseHbDelegator extends BaseDelegator implements IDelegator {

    @Override
    public SystemOrg org() {
        return SystemOrg.HB;
    }
}
