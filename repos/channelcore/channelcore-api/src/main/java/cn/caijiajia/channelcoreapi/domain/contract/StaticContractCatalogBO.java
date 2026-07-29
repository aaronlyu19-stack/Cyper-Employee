package cn.caijiajia.channelcoreapi.domain.contract;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author 黄士民
 * @date 2025/3/3 20:48
 */
@Getter
@Setter
@Accessors(chain = true)
public class StaticContractCatalogBO {

    private String title;

    /**
     * 场景code
     */
    private String sceneCode;

    private String scenePeriod;

    private String sceneName;

    private String fromApp;

    private List<StaticContractTemplateInfo> templateList;

    /**
     * 模版参数
     */
    @Getter
    @Setter
    @ToString
    public static class StaticContractTemplateInfo {
        /**
         * 模版 id
         */
        private Long templateId;

        /**
         * 模版编码
         */
        private String templateCode;

        /**
         * 模版名称
         */
        private String templateName;
        /**
         * 模版版本
         */
        private Integer templateVersion;
        /**
         * 模版状态
         */
        private String templateStatus;
        /**
         * 合同类型
         */
        private String contractType;
        /**
         * 协议主体
         */
        private String protocolBody;
        /**
         * 来源 APP
         */
        private String fromApp;
        /**
         * 资方
         */
        private List<String> banks;
        /**
         * 资金包
         */
        private List<String> assetIds;
        /**
         * api 渠道
         */
        private List<String> apiChannels;
        /**
         * 业务模式
         */
        private List<String> businessModels;
        /**
         * 担保模式
         */
        private List<String> guaranteeModels;
        /**
         * 担保机构
         */
        private List<String> guaranteeAgencies;
        /**
         * 征信机构
         */
        private List<String> creditAgencies;
    }
}
