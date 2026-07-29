package cn.caijiajia.channelcoreapi.domain.contract;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * 贷前协议返回BO
 *
 * @author 黄士民
 * @date 2025/3/4 14:45
 */
@Getter
@Setter
@ToString
public class ContractPreviewBO {

    /**
     * 协议合并文本
     */
    private String content;

    /**
     * 协议模板列表
     */
    private List<ContractTemplateBO> templateRespList;

    @Getter
    @Setter
    @ToString
    public static class ContractTemplateBO {
        /**
         * 协议模板id
         */
        private Long id;

        /**
         * 协议模板code
         */
        private String code;

        /**
         * 协议模板名称
         */
        private String name;

        /**
         * 协议文本内容
         */
        private String content;

        /**
         * 状态
         */
        private String status;

        /**
         * 协议版本
         */
        private Integer version;

        /**
         * 协议存储桶名
         */
        private String bucketName;

        /**
         * 协议参数
         */
        private List<String> paramCodeList;

        /**
         * 协议类型
         */
        private String contractType;
    }
}
