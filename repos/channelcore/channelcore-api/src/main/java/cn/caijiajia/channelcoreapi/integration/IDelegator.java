package cn.caijiajia.channelcoreapi.integration;

import cn.caijiajia.channelcoreapi.constants.SystemOrg;

/**
 * <pre>
 * 外部接口基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/6
 */
public interface IDelegator {

    /**
     * 当前系统主体
     * return SystemOrg
     */
    SystemOrg org();
}
