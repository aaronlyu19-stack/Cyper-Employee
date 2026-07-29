package cn.caijiajia.channelcore.components.integration.egressgateway;

import cn.caijiajia.channelcore.components.common.SecurityService;
import cn.caijiajia.channelcore.resp.ChannelResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class EgressgatewayProxy {


    @Resource
    private EgressgatewayFeignClient egressgatewayFeignClient;


    public String egressPost(String egressAlias,  String url, Object body,
                            Map<String, String> headers) {
        headers = (null == headers) ? Maps.newHashMap() : headers;
        return egressgatewayFeignClient.post(egressAlias, url, headers, body);

    }
}
