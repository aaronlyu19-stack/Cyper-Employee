package cn.caijiajia.channelcoreapi.aspect.tracking;

import cn.caijiajia.channelcoreapi.constants.tracking.TrackingBizCode;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;

import java.lang.annotation.*;

/**
 * <pre>
 * 埋点
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/10/22
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface Tracking {

    /**
     * 埋点节点-必填
     *
     * @return String
     */
    TrackingNode trackingNode();

    /**
     * 解析出参的函数
     *
     * @return String
     */
    String respFunction() default "";

}
