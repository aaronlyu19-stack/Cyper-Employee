package cn.caijiajia.channelcore.components.service.convert;

/**
 * <pre>
 * 渠道差异服务基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/25
 */
public interface BaseRestFulService {

    /**
     * 渠道
     * @return
     */
    String channel();

    /**
     * 服务ID
     */
    String serviceId();
}
