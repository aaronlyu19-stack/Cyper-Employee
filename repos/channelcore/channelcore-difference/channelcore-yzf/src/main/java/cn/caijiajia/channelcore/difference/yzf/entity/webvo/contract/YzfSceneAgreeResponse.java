package cn.caijiajia.channelcore.difference.yzf.entity.webvo.contract;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 协议列表响应
 */
@Getter
@Setter
public class YzfSceneAgreeResponse extends cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody{

    private static final long serialVersionUID = -210053645683831112L;

    /**
     * 协议列表
     */
    private List<ContractInfo> contracts;

    /**
     * 协议详情
     */
    @Data
    public static class ContractInfo {
        /**
         * 合同标题
         */
        private String title;
        /**
         * 合同url
         */
        private String contractUrl;
        /**
         * 是否强弹
         * 1-是 0-否 默认0
         */
        private Integer forcePopup;
    }
}
