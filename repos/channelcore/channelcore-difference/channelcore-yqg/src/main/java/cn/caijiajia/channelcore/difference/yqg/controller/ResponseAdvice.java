package cn.caijiajia.channelcore.difference.yqg.controller;

import cn.caijiajia.channelcore.difference.yqg.entity.ResponseJson;
import cn.caijiajia.channelcore.difference.yqg.entity.YqgResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * <pre>
 * 默认响应拦截
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/3/18
 */
@Slf4j
@ControllerAdvice(basePackages = "cn.caijiajia.channelcore.difference.yqg.controller")
public class ResponseAdvice implements ResponseBodyAdvice {

    @Override
    public boolean supports(MethodParameter methodParameter, Class converterType) {
        return methodParameter.hasMethodAnnotation(RequestMapping.class);
    }

    @Override
    public Object beforeBodyWrite(Object o, MethodParameter methodParameter, MediaType mediaType, Class aClass, ServerHttpRequest serverHttpRequest, ServerHttpResponse serverHttpResponse) {
        log.info("进入返回体重写过程,封装code msg data...");
        if (o instanceof YqgResponse) {
            return o;
        }
        return null == o ? ResponseJson.ok() : ResponseJson.ok(o);
    }

}
