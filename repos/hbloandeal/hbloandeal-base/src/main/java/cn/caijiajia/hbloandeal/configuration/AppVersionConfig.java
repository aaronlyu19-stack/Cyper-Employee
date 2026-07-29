package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * @ClassName AppVersionConfig
 * @Author wangzhenbin
 * @Date 2019/3/18 5:27 PM
 * @Version 1.0
 **/
@Slf4j
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppVersionConfig {

    private Configs configs;

    private Map<String, String> appVersionSupported;

    /**
     * 指定的功能是否支持当前客户端版本
     *
     * @param appVersionEnum 指定的功能
     * @return
     */
    public static boolean supported(AppVersionEnum appVersionEnum, Configs configs) {

        //微信小程序放行 or 支付宝小程序放行
        String rc = StringUtil.isNotEmptyToString(ParameterThreadLocal.getRequestChannel());
        List<String> supportMiniChannelList = configs.getAppVersionSupportMiniChannel();
        if (CollectionUtils.isNotEmpty(supportMiniChannelList) && supportMiniChannelList.contains(rc)) {
            return true;
        }


        // 校验客户端传入参数的有效性
        String os = ParameterThreadLocal.getOs();
        Integer version = ParameterThreadLocal.getIv();
        if (StringUtils.isBlank(os) || version == null) {
            return false;
        }
        if ("h".equals(os)) {
            return true;
        }

        // 配置不存在则取默认进行判断
        AppVersionConfig appVersionConfig = configs.getAppVersionConfig();
        if (appVersionConfig == null || MapUtils.isEmpty(appVersionConfig.getAppVersionSupported())) {
            return versionSupportedDefault(os, version, appVersionEnum);
        }
        String value = appVersionConfig.getAppVersionSupported().get(appVersionEnum.getKey());
        if (StringUtils.isBlank(value)) {
            return versionSupportedDefault(os, version, appVersionEnum);
        }
        // 解析配置并判断
        value = "{" + value + "}";
        try {
            JSONObject jsonObject = JSON.parseObject(value);
            String numStr = jsonObject.getString(os);
            if (StringUtils.isBlank(numStr)) {
                return false;
            }
            int numFixed = Integer.parseInt(numStr);
            if ("i".equals(os)) {
                return version >= numFixed;
            } else if ("a".equals(os)) {
                return version >= numFixed;
            } else {
                return false;
            }
        } catch (Exception e) {
            log.error("app版本支持配置出错, uid: " + ParameterThreadLocal.getUid() +
                    " ,key: " + appVersionEnum.getKey() +
                    " ,os: " + os +
                    " ,version: " + version, e);
            return false;
        }
    }

    /**
     * 程序中配置的默认客户端版本是否被支持
     *
     * @param os             客户端系统类型
     * @param version        当前客户端版本号
     * @param appVersionEnum 支持的客户端版本枚举
     * @return
     */
    private static boolean versionSupportedDefault(String os, int version, AppVersionEnum appVersionEnum) {
        if (appVersionEnum.getAndroidVersion() == null || appVersionEnum.getIosVersion() == null) {
            return false;
        }
        if ("i".equals(os)) {
            return version >= appVersionEnum.getIosVersion();
        } else if ("a".equals(os)) {
            return version >= appVersionEnum.getAndroidVersion();
        } else {
            return false;
        }
    }
}
