package cn.caijiajia.channelcore.components.service.notify;


import cn.caijiajia.channelcore.components.common.SecurityService;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.integration.egressgateway.EgressgatewayProxy;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.resp.ChannelResp;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.tradengine.apply.common.req.ApplyReq;
import cn.caijiajia.tradengine.apply.common.resp.ApplyResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.C;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.function.Function;


/**
 * @author wuxiaoxing
 * @date 2023/5/9 15:19
 */
@Service
@Slf4j
public class NotifyIntegrationService {
    @Autowired
    private SecurityService securityService;
    @Resource
    private EgressgatewayProxy egressgatewayProxy;


    public <T> T egressPost(String channel, String egressAlias, String functionCode, String url, Object body, Class<T> cls) {
        log.info("{} {} 推送明文报文是：{}", channel, functionCode, JSON.toJSONString(body));
        ChannelResp requestBody = securityService.encrypt(body, channel, ChannelResp.class);
        log.info("{} {} 推送加密报文是：{}", channel, functionCode, JSON.toJSONString(requestBody));
        String respData = egressgatewayProxy.egressPost(egressAlias, url, requestBody, null);
        log.info("{} {} 响应报文是：{}", channel, functionCode, respData);
        if (Objects.isNull(respData)) {
            return null;
        }
        //解密响应报文
        respData = securityService.decryptAll(respData, channel);
        log.info("{} {} 解密后报文是：{}", channel, functionCode, respData);
        if (null != cls) {
            return JSON.parseObject(JSON.toJSONString(respData), cls);
        }
        return null;
    }

    /**
     * postChannelMessage
     * @param bizBody 输入业务数据
     * @param configBo 配置文件
     * @param functionCode 方法
     * @param convert 转换函数
     * @param <T> 输入业务类型
     * @param <K> 输出类型
     */
    public<T, K> void notifyChannelMessage(T bizBody, ChannelConfigBo configBo, String functionCode, Function<T,K> convert) {
        try {
            K res = convert.apply(bizBody);
            // 获取地址
            egressPost(configBo.getChannel(), configBo.getEgressAlias(), functionCode, configBo.getUrlMap().get(functionCode), res, null);
        } catch (Exception e) {
            log.info("通知失败", e);
        }

    }

    /**
     * postChannelMessage
     * @param bizBody 输入业务数据
     * @param configBo 配置文件
     * @param functionCode 方法
     * @param convert 转换函数
     * @param convertResp 转换结果函数
     * @param cls 结果返回接受类
     * @return 结果
     * @param <T> 输入业务类型
     * @param <K> 输出类型
     * @param <M> 返回类型
     * @param <N> 返回业务类型
     */
    public<T, K, M, N> N postChannelMessage(T bizBody, ChannelConfigBo configBo, String functionCode, Function<T,K> convert, Function<M,N> convertResp, Class<M> cls) {
        K req = convert.apply(bizBody);
        // 获取地址
        M resp = egressPost(configBo.getChannel(), configBo.getEgressAlias(), functionCode, configBo.getUrlMap().get(functionCode), JSON.toJSONString(req), cls);
        return convertResp.apply(resp);
    }
}
