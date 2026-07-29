package cn.caijiajia.payment.service.middleware.confplus.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
public enum ConfplusConfigCode {

    /**
     * confplus客户端更新用配置信息
     */
    PAY_MGR_CORPORATE_MERCH_PAY("payment_pay_mgr_corporate_merch_pay", "公对公打款配置"),

    /**
     * 非足额代扣配置
     */
    NOT_FULL_WITHHOLD_CONFIG("payment_pay_mgr_not_full_pay_withhold", "非足额代扣配置"),

    ;

    @Getter
    private String name;
    @Getter
    private String caption;

    ConfplusConfigCode(String name, String caption) {
        this.name = name;
        this.caption = caption;
    }
}
