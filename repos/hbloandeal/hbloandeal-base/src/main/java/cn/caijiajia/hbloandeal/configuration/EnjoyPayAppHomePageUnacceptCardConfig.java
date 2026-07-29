package cn.caijiajia.hbloandeal.configuration;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayAppHomePageUnacceptCardConfig {

    /**
     * 头部角标
     */
    private String cardLogoUrl;

    /**
     * 头部信息
     */
    private String topInfo;

    /**
     * 卡片主信息
     */
    private String primaryInfo;

    /**
     * 卡片次要信息
     */
    private String secondaryInfo;

    /**
     * 按钮名称
     * */
    private String buttonName;

    /**
     * 跳转路径
     * */
    private String buttonUrl;
}
