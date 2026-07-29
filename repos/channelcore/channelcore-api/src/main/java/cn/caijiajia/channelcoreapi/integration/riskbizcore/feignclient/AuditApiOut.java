package cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuditApiOut {

    /**
     * 重资产撞库结果
     */
    @JSONField(name = "if_ent_flg")
    private String ifEntFlg;
    /**
     * 风险返回码
     */
    @JSONField(name = "add_code")
    private String addCode;
    /**
     * 是否swap客群
     */
    @JSONField(name = "if_swap_in")
    private String ifSwapIn;

    /**
     * 快手用户等级
     */
    @JSONField(name = "ks_zk_user_level")
    private String ksZkUserLevel;

    /**
     * 是否支持简易实名（二要素授信）
     */
    @JSONField(name = "ks_two_factor_credit_tag")
    private String ksZkSupportSimpleIdentity;
}
