package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import com.google.common.collect.Lists;
import lombok.Getter;

import java.util.List;

/**
 * 上海农商行配置
 */
@Getter
@AppConf
public class SrcBankConfigs {

    /**
     * 上农切换扣款 老的assetId配置
     */
    @ConfElement(name = "srcbank_switch_old_assetId")
    private List<String> oldAssetId = Lists.newArrayList("SRCBANK","SRCBANK_ZSPH");

    /**
     * 上农切换扣款 新的assetId配置
     */
    @ConfElement(name = "srcbank_switch_new_assetId")
    private List<String> newAssetId = Lists.newArrayList("SRCBANK_ZHX_ZK", "SRCBANK_ZSPH_ZK");

}
