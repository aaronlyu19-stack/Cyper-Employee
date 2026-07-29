package cn.caijiajia.channelcoreapi.processor;

/**
 * 定义业务流通用协议，后续业务流上下文都需实现
 *
 * @author 黄士民
 * @date 2024/12/26 10:59
 */
public interface IBizContext {

    String getChannel();

    void setChannel(String channel);
}
