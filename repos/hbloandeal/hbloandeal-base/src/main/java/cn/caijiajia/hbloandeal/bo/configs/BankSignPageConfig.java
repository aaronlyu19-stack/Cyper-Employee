package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

import java.util.Optional;

/**
 * 银行卡签约页面话术配置
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankSignPageConfig {

    /**
     * 默认配置
     */
    public static final String DEFAULT_SIGN_NOTICE = "完成银行卡签约后，借款成功率可提升至98%";
    public static final String DEFAULT_SIGN_TIP = "建议选择您常用的储蓄卡进行签约";

    // 签约公告
    private String notice;
    // 签约话术
    private String tip;

    public static String getNotice(BankSignPageConfig bankSignPageConfig) {
        String notice = Optional.ofNullable(bankSignPageConfig).orElseGet(BankSignPageConfig::new).getNotice();
        return Optional.ofNullable(notice).orElse(DEFAULT_SIGN_NOTICE);
    }

    public static String getTip(BankSignPageConfig bankSignPageConfig) {
        String notice = Optional.ofNullable(bankSignPageConfig).orElseGet(BankSignPageConfig::new).getTip();
        return Optional.ofNullable(notice).orElse(DEFAULT_SIGN_TIP);
    }

}
