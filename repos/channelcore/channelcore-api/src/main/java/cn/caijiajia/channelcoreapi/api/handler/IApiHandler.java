package cn.caijiajia.channelcoreapi.api.handler;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

/**
 * <pre>
 * api 接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/26
 */
public interface IApiHandler<T extends BaseReq, R extends BaseResp> {

    /**
     * api 方法名
     *
     * @return 方法名
     */
    String method();

    /**
     * 处理请求
     *
     * @param t 入参
     * @return 出参
     */
    R handle(T t);

    /**
     * 请求类
     *
     * @return 请求类类型
     */
    Class<T> requestClass();

    /**
     * 处理请求
     *
     * @param messageBody 入参
     * @return 出参
     */
    default String apply(String messageBody) {
        final T t = JSON.parseObject(messageBody, this.requestClass());
        ValidateUtil.validate(t);
        final R resp = this.handle(t);
        return JSON.toJSONString(resp);
    }
}
