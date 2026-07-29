package cn.caijiajia.channelcore.components.integration.file;

import cn.caijiajia.channelcore.components.integration.egressgateway.EgressgatewayFeignClient;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.Checker;
import com.google.common.collect.Maps;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

@Slf4j
@Service
public class ThridFileService {
    @Resource
    private EgressgatewayFeignClient egressgatewayFeignClient;
    public InputStream downThirdFile(String egressAlias, String path) throws IOException {
        Checker.checkFalseThrowSeverException(StringUtils.isBlank(egressAlias), ChannelBusinessErrorEnum.SERVICE_ERROR, "网关地址为空");
        Map<String, String> paramEncoding = Maps.newHashMap();
        log.info("egressgateway下载文件alias:{} path:{} params:{}", egressAlias, path, paramEncoding);
        Response response = egressgatewayFeignClient.downloadFile(egressAlias, path, paramEncoding);
        Response.Body body = response.body();
        return body.asInputStream();
    }
}
