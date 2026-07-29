package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

import java.util.HashMap;

/**
 * 网络加速代理配置
 *
 * @author 林选伟
 * @date 2021/10/30 10:42 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendIpProxyConfig {

    /**
     * 还呗的代理域名
     */
    private HashMap<String, String> hbProxy;

    /**
     * 直销的代理域名
     */
    private HashMap<String, String> dsProxy;
}
