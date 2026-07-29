package cn.caijiajia.hbloandeal.vo.configs;

import lombok.*;

import java.util.Map;

/**
 * @author shehong
 * @date 2019/2/18
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardTemplateConfig {
    /**
     * 第一个key是业务类型:BALANCE_TRANSFER,CASH
     * 第二个key是业务开通状态:APP_ACCEPT_H5_ACCEPT,APP_ACCEPT_H5_NOT_ACCEPT,APP_NOT_ACCEPT
     *
     **/
    private Map<String, Map<String, AccountCard>> accountCardMap;

    @Setter
    @Getter
    public static class AccountCard {

        /** 主信息 */
        private String primaryInfo;

        /** 次要信息 */
        private String secondaryInfo;

        /** 内容 */
        private String content;

        /** 图标路径 */
        private String imageUrl;

        /** 按钮话术 */
        private String buttonName;

        /** 按钮跳转链接 */
        private String buttonUrl;

        /** 是否内部跳转链接 */
        private Boolean innerUrlBool;
    }
}
