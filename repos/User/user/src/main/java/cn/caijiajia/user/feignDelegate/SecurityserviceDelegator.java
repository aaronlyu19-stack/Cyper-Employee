package cn.caijiajia.user.feignDelegate;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.threadlocal.RequestThreadLocal;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * @author zhangjiwei
 * @date 2019/8/1
 */
@Component
public class SecurityserviceDelegator {

    @Autowired
    private SecurityserviceFeignDelegator securityserviceFeignDelegator;

    public void verifySign(String url) throws IOException {

        Map<String, Object> requestMap = Maps.newHashMap();
        String requestMethod = RequestThreadLocal.getRequestMethod();
        if ("POST|PUT".contains(requestMethod)) {
            requestMap.put("type", "B");
            requestMap.put("requestBody", RequestThreadLocal.getRequestBody());
        } else if ("GET|DELETE".contains(requestMethod)) {
            requestMap.put("type", "P");
            requestMap.put("requestParameters", convertRequestParameterMap());
        }
        requestMap.put("sign", ParameterThreadLocal.getSign());
        requestMap.put("timestamp", ParameterThreadLocal.getTimestamp());
        requestMap.put("url", url);
        securityserviceFeignDelegator.verifySign(requestMap);
    }

    private Map<String, String> convertRequestParameterMap() {
        Map<String, String[]> requestParameters = RequestThreadLocal.getRequestParameters();
        Map<String, String> requestParameterMap = Maps.newHashMap();
        Set<Map.Entry<String, String[]>> entries = requestParameters.entrySet();
        for (Map.Entry<String, String[]> entry : entries) {
            String name = entry.getKey();
            if (name.startsWith("p_") || name.startsWith("r_") || name.startsWith("s_")) {
                continue;
            }
            String[] strings = requestParameters.get(name);
            requestParameterMap.put(name, strings[0]);
        }
        return requestParameterMap;
    }
}
