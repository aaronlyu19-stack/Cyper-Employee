package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/30
 */
@Data
public class PayChannelBaseUrlConfig {

    private Boolean egressEnabled;

    private String baseEgressHost;

    private Map<String, GwApiUri> gwApiUriMap;

    public String calcRealAbsolutePath(String gwApi) {
        GwApiUri gwApiUri = safetyGwApiUrl(gwApi);
        String baseRealHost = trimHost(gwApiUri.getBaseRealHost());
        String path = trimPath(gwApiUri.getPath());
        if (baseRealHost == null || path == null) {
            throw  new CjjServerException(ErrorRspCodeEnum.PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND.getCode(), ErrorRspCodeEnum.PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND.getMsg(), gwApi + " - " + JSON.toJSONString(gwApiUri));
        }
        return baseRealHost + "/" + path;
    }

    public String calcEgressAbsolutePath(String gwApi) {
        GwApiUri gwApiUri = safetyGwApiUrl(gwApi);
        String baseHost = trimHost(baseEgressHost);
        if (baseHost == null) {
            throw  new CjjServerException(ErrorRspCodeEnum.PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND.getCode(), ErrorRspCodeEnum.PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND.getMsg(), baseEgressHost + " - " + gwApi + " - " + JSON.toJSONString(gwApiUri));
        }
        return baseHost + "/" + calcEgressRelativePath(gwApi, gwApiUri);
    }

    public String calcEgressRelativePath(String gwApi) {
        return calcEgressRelativePath(gwApi, safetyGwApiUrl(gwApi));
    }

    private GwApiUri safetyGwApiUrl(String gwApi) {
        GwApiUri gwApiUri = MapUtils.getObject(gwApiUriMap, gwApi);
        if (gwApiUri == null) {

            throw  new CjjServerException(ErrorRspCodeEnum.PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND.getCode(), ErrorRspCodeEnum.PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND.getMsg(), gwApi + " - " + JSON.toJSONString(gwApiUriMap));
        }
        return gwApiUri;
    }

    private String calcEgressRelativePath(String gwApi, GwApiUri gwApiUri) {
        String path = trimPath(gwApiUri.getPath());
        String appAlias = trimAppAlias(gwApiUri.getAppAlias());
        if (appAlias == null || path == null) {
            throw  new CjjServerException(ErrorRspCodeEnum.PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND.getCode(), ErrorRspCodeEnum.PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND.getMsg(), gwApi + " - " + JSON.toJSONString(gwApiUri));
        }
        return appAlias + "/" + path;
    }

    private String trimAppAlias(String appAlias) {
        appAlias = StringUtils.trimToNull(appAlias);
        appAlias = StringUtils.removeStart(appAlias, "/");
        appAlias = StringUtils.removeEnd(appAlias, "/");
        return appAlias;
    }

    private String trimHost(String host) {
        return StringUtils.removeEnd(StringUtils.trimToNull(host), "/");
    }

    private String trimPath(String path) {
        return StringUtils.removeStart(StringUtils.trimToNull(path), "/");
    }

    @Data
    public static class GwApiUri {

        /**
         * 真实主机
         */
        private String baseRealHost;

        /**
         * 应用别名
         */
        private String appAlias;

        /**
         * 路径
         */
        private String path;
    }

}
