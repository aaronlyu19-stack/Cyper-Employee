package cn.caijiajia.fundcore.bo.fundcorebo;

import lombok.*;

import java.util.List;

/**
 * 标准协议回灌BO
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CommonEsignRechargeBo {

    /**
     * 资方
     */
    private String bank;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 协议模板code
     */
    private String contractTemplateCode;

    /**
     * 协议回灌数禾文件名
     */
    private String shuheFileName;

    /**
     * 协议回灌需要hold的时间
     */
    private String contractRechargePausedRedisKey;

    /**
     * 协议回灌confplus配置
     */
    private TemplateCodeConfig templateCodeConfig;

    /**
     * 文件目标日期
     * 对于SFTP路径多参数的协议，协议文件日期存在3种情况：
     * 1.授信日期或放款日期
     * 2.当前日期
     * 3.非1、2的其他任意日期
     */
    private String bizDate;

    @Data
    public static class TemplateCodeConfig{

        /**
         * 需要回灌的协议模板code
         */
        private String templateCode;

        /**
         * 文件网关ID
         */
        private String filegwInterfaceId;

        /**
         * 文件路径是否多参数
         */
        private boolean isSpecialParam;

    }


}