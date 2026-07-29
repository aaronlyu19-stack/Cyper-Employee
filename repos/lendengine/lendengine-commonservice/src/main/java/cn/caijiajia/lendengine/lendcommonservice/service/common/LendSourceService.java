package cn.caijiajia.lendengine.lendcommonservice.service.common;

import cn.caijiajia.applycenter.sdk.ApplyChannelManager;
import cn.caijiajia.applycenter.sdk.bo.ChannelInfoBo;
import cn.caijiajia.lendengine.common.bo.SimpleValueResp;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.sunline.common.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能:处理渠道信息公共服务
 *
 * @author 刘豪
 * @date 2025/7/7
 */

@Service
@Slf4j

public class LendSourceService implements ApplicationContextAware {

    public static final String CALLBOX = "CALLBOX";
    public static final String HB_DS = "HB_DS";
    public static final String H5 = "H5";
    public static final String APP = "APP";
    public static final String LANSHAN = "LANSHAN";
    public static final String CALLBOX_DESC = "外呼";
    public static final String CLAUDE_CODE = "CLAUDECODE";

    private static LcConfigs lcConfigs;

    /**
     * lendSource处理开关
     *
     * @return true 走sdk/false 走枚举
     */
    public static boolean lendSourceSdkSwitch() {
        return 1 == lcConfigs.getLendSourceSdkSwitch();
    }

    /**
     * 渠道处理开关
     * @return true 走sdk false 走枚举
     */
    public static boolean lendSupportChannelSwitch() {
        return 1 == lcConfigs.getLendSupportChannelSwitch();
    }

    /**
     * 渠道处理
     *
     * @param lendSourceCode  渠道别名获取二级渠道
     * @return 二级渠道
     */
    public static String getChannel(String lendSourceCode) {
        try {
            if (StringUtils.isBlank(lendSourceCode)){
                return "unknown";
            }
            String channel = ApplyChannelManager.getSceChannelByAlias(lendSourceCode);
            return StringUtils.isBlank(channel) ? lendSourceCode : channel.toUpperCase();
        } catch (Exception e) {
            log.error("lendSourceCode:{}", lendSourceCode, e);
            return lendSourceCode;
        }
    }


    /**
     * 获取渠道别名
     *
     * @param channelOrAlias  渠道别名获取二级渠道
     * @return 渠道别名
     */
    public static String transferToAlias(String channelOrAlias) {
        try {
            return ApplyChannelManager.transferToAlias(channelOrAlias);
        } catch (Exception e) {
            log.error("transferToAlias error channelOrAlias:{}", channelOrAlias, e);
            return channelOrAlias;
        }
    }

    /**
     * 兼容旧数据，返回string类型数据
     * @param value 渠道别名
     * @return 渠道别名
     */
    public static String forName(String value) {
        if (CALLBOX_DESC.equals(value))
            return CALLBOX;
        return value;
    }


    /**
     * 判断是否为HB_DS
     * @param value 渠道信息
     * @return true 是直销，false 否
     */
    public static boolean isHbDs(String value) {
        return HB_DS.equalsIgnoreCase(value);
    }

    /**
     * 判断是否为电销
     * @param value 渠道信息
     * @return true 是电销，false 否
     */
    public static boolean isCallbox(String value) {
        return CALLBOX.equalsIgnoreCase(value);
    }

    /**
     * 判断是否为H5
     * @param value 渠道信息
     * @return true 是H5，false 否
     */
    public static boolean isH5(String value) {
        return H5.equalsIgnoreCase(value);
    }

    /**
     * 判断是否为APP
     * @param value 渠道信息
     * @return true 是APP，false 否
     */
    public static boolean isApp(String value) {
        return APP.equalsIgnoreCase(value);
    }


    /** 是否是Lanshan
     * @param value 渠道信息
     * @return true 是Lanshan，false 否
     */
    public static boolean isLanshan(String value) {
        return LANSHAN.equalsIgnoreCase(value);
    }

    /** 是否是API
     * @param value 渠道信息
     * @return true 是API，false 否
     */
    public static boolean isApi(String value) {
        String channel = ApplyChannelManager.getParentChannelByAliasOrSecChannel(value);
        return channel != null && channel.equalsIgnoreCase("API");
    }

    /** 是否是某个API
     * @param value 渠道信息
     * @return true 是API，false 否
     */
    public static boolean isSomApi(String value, String apiName) {
        String channel = ApplyChannelManager.transferToAlias(value);
        return apiName.equalsIgnoreCase(channel);
    }

    /**
     * 判断是否为ClaudeCode
     * @param lendSource 渠道信息
     * @return true 是ClaudeCode，false 否
     */
    public static boolean isClaudeCode(String lendSource) {
        return CLAUDE_CODE.equalsIgnoreCase(lendSource);
    }

    /**
     * 获取所有渠道
     * @return 渠道列表
     */
    public List<SimpleValueResp> getAllLendSourceCode() {
        if (Boolean.TRUE.equals(lendSupportChannelSwitch())) {
            List<ChannelInfoBo> allChannelInfo = ApplyChannelManager.getAllChannelInfo();
            return allChannelInfo.stream()
                    .filter(channelInfoBo -> CollectionUtils.isNotEmpty(channelInfoBo.getChannelAliases()))
                    .filter(channelInfoBo -> StringUtils.isNotBlank(channelInfoBo.getChannelAliases().get(0)))
                    .map(channelInfoBo -> SimpleValueResp.builder()
                            .value(channelInfoBo.getChannelAliases().get(0))
                            .caption(buildChannelName(channelInfoBo))
                            .build())
                    .collect(Collectors.toList());
        }
        return Arrays.stream(LendSourceCode.values())
                .map(code -> SimpleValueResp.builder()
                        .value(code.name())
                        .caption(code.getCaption())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        lcConfigs = applicationContext.getBean(LcConfigs.class);
    }

    /**
     * 构建渠道名称
     * @param channelInfoBo 渠道信息对象，包含渠道名称、别名和有效性状态
     * @return 返回构建后的渠道名称，如果渠道有效则返回原始名称，如果无效则在名称后添加"(已下线)"标识
     */
    private String buildChannelName(ChannelInfoBo channelInfoBo) {
        // 构建基础渠道名称，格式为：渠道名称-第一个渠道别名)
        String channelName = channelInfoBo.getChannelName() + "-" + channelInfoBo.getChannelAliases().get(0);
        // 根据渠道有效性状态决定是否添加下线标识
        if (channelInfoBo.isValid()) {
            return channelName;
        }
        return channelName.concat("(已下线)");

    }


}
