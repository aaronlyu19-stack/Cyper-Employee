package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

/**
 * 轻重资产大额贷跳转链接配置
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HugeLoanUrlConfig {

    // 魔方标签
    public String magicLabel;
    // 跳转链接
    public String jumpUrl;

}
