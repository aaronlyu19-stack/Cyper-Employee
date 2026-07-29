package cn.caijiajia.hbloandeal.configuration;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.configuration
 * @date:2020/11/30
 **/
@Setter
@Getter
public class SettleCertificateConfig {

    private SettleCertificateInfo settleCertificateInfo;

    private List<String> settleReason;

    @Setter
    @Getter
    public static class SettleCertificateInfo {
        private String settleCertificateTitle;

        private String settleCertificateUrl;
    }
}
