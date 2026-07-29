package cn.caijiajia.hbloandeal.bo.configs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @program: hbloandeal
 * @description: h5借款配置
 * @author: gyk
 * @create: 2021-08-10
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class H5LendPageConfig {

    private String mPassRouteUrl;

    private H5Stage h5Stage;

    private H5Repayment h5Repayment;

    private String h5couponItem;

    private String noneReadAgreementButtonText;

    private String readAgreementButtonText;

    //轻资产路由链接
    private String lightMPassRouteUrl;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class H5Stage {

        private String key;

        private String disclaimers;

        private String subtitle;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class H5Repayment {

        private String titleKey;

        private String titleValue;

        private String anyRepayTitleValue;

        private String anyRepayKey;

        private String repayPlanRichText;

        private String tag;
        //灵活还款二期富文本
        private String freeRepayPlanRichText;
    }
}
