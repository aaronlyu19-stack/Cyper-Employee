package cn.caijiajia.channelcore.components.domain;


import cn.caijiajia.channelcore.enums.Indicator;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xiayu
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("渠道配置对象")
public class ChannelConfigBo implements Serializable {
    private static final long serialVersionUID = 1226429091403009998L;

    private String channel;

    private String host;

    private int port;

    private String username;

    private String password;

    private int maxTotal = 200;

    private int minIdle = 8;

    private int maxIdle = 100;

    private boolean useSftpPool = true;

    /**
     * 是否使用文件网关传输文件
     */
    private boolean useFileGw = false;

    /**
     * 放款方
     */
    private String bank;

    /**
     * 放款产品
     */
    private String assetId;

    private String assetType = "HEAVY";

    private List<GuaranteeCompanyMapBo>  guaranteeCompanyList = new ArrayList<>();

    private Map<String, String> urlMap = new HashMap<>();

    private String egressAlias;

    /**
     * 文件网关接口id
     */
    private String fileGwInterfaceId;

    private Map<String, String> interfaceCodeMap = new HashMap<>();

    /**
     * 用户注销检查开关
     */
    private Indicator checkCloseStatus = Indicator.Y;

    /**
     * 渠道资金配置
     */
    private Map<String, ChannelAssetConfig> channelAssetConfigMap = new HashMap<>();

    /**
     * 渠道资金配置
     */
    @Getter
    @Setter
    public static class ChannelAssetConfig {
        /**
         * 放款方
         */
        private String bank;

        /**
         * 放款资金包
         */
        private String assetId;
    }
}


