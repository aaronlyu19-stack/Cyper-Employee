package cn.caijiajia.channelcore.feignclient.proxy;

import cn.caijiajia.channelcore.feignclient.config.ProductBaseGrayConfig;
import cn.caijiajia.channelcore.feignclient.logmonitor.UserInfoLogMonitorKey;
import cn.caijiajia.channelcore.feignclient.logmonitor.UserInfoLogMonitorService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.function.Function;

/**
 * ProductbaseProxyService
 *
 * @author wangtaotao
 */
@Component
@Slf4j
public class ProductbaseProxyService {
    @Autowired
    private ProductBaseGrayConfig productBaseGrayConfig;
    @Autowired
    private UserInfoLogMonitorService userInfoLogMonitorService;

    /**
     * 灰度处理指定器
     *
     * @param pbReq        productbase请求
     * @param ccReq        channelcore请求
     * @param pbService    productbase服务
     * @param ccService    channelcore服务
     * @param uid          用户id
     * @param interfaceKey 接口标识
     * @param <PBreq>      productbase泛型
     * @param <CCreq>      channelcore泛型
     * @param <RES>        响应泛型
     * @return 响应
     */
    public <PBreq, CCreq, RES> RES execute(PBreq pbReq, CCreq ccReq, Function<PBreq, RES> pbService, Function<CCreq, RES> ccService, String uid, UserInfoLogMonitorKey interfaceKey) {
        if (productBaseGrayConfig.switchChannelcore(interfaceKey.name())) {
            return ccService.apply(ccReq);
        }
        RES pbRes = pbService.apply(pbReq);
        if (productBaseGrayConfig.inGray(interfaceKey.name(), uid)) {
            RES ccRes;
            try {
                ccRes = ccService.apply(ccReq);
            } catch (Exception e) {
                log.error("调用channelcore接口[{}]异常,uid = [{}]", interfaceKey.getInterfaceCode(), uid, e);
                return pbRes;
            }
            boolean equals = equal(pbRes, ccRes);
            if (!equals) {
                userInfoLogMonitorService.logMonitor(interfaceKey, pbRes, ccRes);
            }
            if (productBaseGrayConfig.inSwitch(interfaceKey.name(), uid)) {
                return ccRes;
            }
        }
        return pbRes;
    }

    private boolean equal(Object obj1, Object obj2) {
        if (Objects.nonNull(obj1) && Objects.nonNull(obj2)) {
            return JSON.toJSONString(obj1).equals(JSON.toJSONString(obj2));
        }
        return false;
    }
}
