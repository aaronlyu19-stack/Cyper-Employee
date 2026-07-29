package cn.caijiajia.channelcore.difference.jingdong.absfactory.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * 读取配置文件信息
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Configuration
@PropertySource(value = "classpath:config_absfactory-crpl-${spring.profiles.active}.properties")
public class AbsFactoryConfig {
    /**
     * 云工厂资产端平台公钥证书
     */
    @Value("${abs-factory.assets.platform-cer}")
    public String platformCer;
    /**
     * 资产方机构私钥
     */
    @Value("${abs-factory.assets.assets-pfx}")
    public String assetsPfx;
    /**
     * 资产方机构私钥对应的密码
     */
    @Value("${abs-factory.assets.assets-secret}")
    public String assetsSecret;
    /**
     * 资产方机构号
     */
    @Value("${abs-factory.assets.org-code}")
    public String assetsOrgCode;
    /**
     * 资产方项目号
     */
    @Value("${abs-factory.assets.pro-no}")
    public String assetsProNo;
    /**
     * 资产端请求地址前缀
     */
    @Value("${abs-factory.assets.egress-alias}")
    public String assetsEgressAlias;
    /**
     * 用户银行卡
     * 授信时无银行卡,确渠道确认写死配置
     */
    @Value("${abs-factory.assets.user-bank-no}")
    public String userBankCard;
    /**
     * 授信申请地址
     */
    @Value("${abs-factory.assets.credit-apply-url}")
    public String creditApplyUrl;
    /**
     * 授信查询地址
     */
    @Value("${abs-factory.assets.credit-query-url}")
    public String creditQueryUrl;

}
