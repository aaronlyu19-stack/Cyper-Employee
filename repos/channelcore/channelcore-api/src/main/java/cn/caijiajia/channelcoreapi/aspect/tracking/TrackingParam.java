package cn.caijiajia.channelcoreapi.aspect.tracking;

import java.lang.annotation.*;

/**
 * <pre>
 * 埋点节点
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/10/22
 */
@Target({ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface TrackingParam {

    String method() ;
}
