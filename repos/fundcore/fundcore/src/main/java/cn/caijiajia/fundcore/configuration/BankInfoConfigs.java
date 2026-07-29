package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.List;
import java.util.Map;

/**
 * @Author wangjingyuan
 * @Date 2019-06-24 19:37
 * @Version 1.0
 **/
@Getter
@AppConf
public class BankInfoConfigs {

    /**
     * 资方特性配置
     */
    @ConfElement(name = "fundcore_bank_info_config")
    private Map<String, BankInfoConfig> bankInfoConfig;

    /**
     * 当前应用支持的资方列表
     */
    @ConfElement(name = "fundcore_support_bank_config")
    private Map<String, List<String>> supportBankConfig;

    /**
     * 支持退汇的资方列表
     */
    @ConfElement(name = "bankdocking_support_reexChange_bank")
    private List<String> supportReexChangeBank;

    /**
     * 轻资产资方授信禁申期配置
     */
    @ConfElement(name = "fundcore_forbidden_conf")
    private Map<String, Integer> fundForbiddenConf = Maps.newHashMap();

    /**
     * 资方授信、放款、还款交易 成功失败字典编码
     *
     */
    @ConfElement(name = "fundcore_respcode_mapping_key_conf")
    private Map<String, String> fundRespCodeDictConfig;

    /**
     * 公共库配置
     */
    @ConfElement(name = "fundcore_public_db_conf")
    private Map<String, List<String>> fundcorePublicDBConfig;

    /**
     * 应结数据配置生效时间
     */
    @ConfElement(name = "fundcore_due_settle_data_effective_config")
    private Map<String, List<String>> dueSettleEffectiveDateConfig = Maps.newHashMap();

}
