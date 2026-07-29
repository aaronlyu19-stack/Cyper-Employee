package cn.caijiajia.channelcore.service.difference.http;

import cn.caijiajia.channelcore.service.bo.degradation.ApiDegradationRequest;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <pre>
 * 接口降级服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/25
 */
public interface IApiDegradationService extends BaseRestFulService {

    /**
     * 入参解密处理
     * @return
     */
    @Override
    default String serviceId() {
        return RestFulServices.SERVICE_DEGRADATION.getServiceId();
    }

    /**
     * 检查接口是否降级
     * @param apiDegradationRequest
     */
    void checkDegradation(ApiDegradationRequest apiDegradationRequest);

    /**
     * 按正则截取字符串
     *
     * @param source
     * @param reg
     * @return
     */
    default String substringAfter(String source, String reg) {
        if (StringUtils.isNotBlank(source)) {
            Pattern pattern = Pattern.compile(reg);
            Matcher matcher = pattern.matcher(source);
            if (matcher.find()) {
                return StringUtils.substringAfter(source, matcher.group());
            }
        }
        return source;
    }
}
