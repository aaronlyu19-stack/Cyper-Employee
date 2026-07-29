package cn.caijiajia.lendengine.common.bo.dingnotice;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundconfig.bo
 * @BelongsProject: fundconfig
 * @Description：资金排期钉钉通知配置Bo
 * @date 2023-10-30 10:39
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FundScheduleDingNoticeConfBo {

    /**
     * 钉hook url
     */
    private String dingHooksUrl;

    /**
     * token
     */
    private String dingToken;

    /**
     * 资金熔断管理页面url
     */
    private String lendFuseConfigUrl;


}
