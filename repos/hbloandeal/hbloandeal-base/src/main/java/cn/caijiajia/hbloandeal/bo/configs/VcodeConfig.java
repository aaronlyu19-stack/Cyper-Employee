package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

import java.util.List;
import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VcodeConfig {

    /** 协议支付路由*/
    private List<String> banks;

    /** 发卡行发短信 */
    private String issuerSend;

    /** 发卡行发短信 */
    private String issuerOrAssetBankSend;

    /** 添加新卡发卡行发短信 */
    private String bindCardIssuerSend;

    /** 动码验证异常相关配置 */
    private Map<String, ExceptionConfig> exceptionConfig;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExceptionConfig{
        private String msg;
        private boolean needJump;//是否需要跳转到其他页面
        private boolean needRefresh;//是否需要刷新页面
        private String jumpPage;
    }

}
