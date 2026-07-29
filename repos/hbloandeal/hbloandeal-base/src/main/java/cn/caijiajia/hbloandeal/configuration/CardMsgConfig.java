package cn.caijiajia.hbloandeal.configuration;

import lombok.*;

/**
 * @ClassName CardMsgConfig
 * @Author wangzhenbin
 * @Date 2019/3/16 3:37 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardMsgConfig {

    /**
     * 设置卡消息
     */
    private String setCardMsg;

    /**
     * 绑卡不支持话术
     */
    private String bindCardNoSupport;

    /**
     * 轻资产机构设置默认卡失败
     */
    private String assetLiteSetDefaultCardFail;
}
