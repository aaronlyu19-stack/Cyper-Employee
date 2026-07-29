package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.ygxjcfc.builder;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.FundConfigs;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.builder.ContractBuilder;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Created by huangshimin on 2021-05-13.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YGXJCFC)
public class YgxjcfcBaseBuilder implements ContractBuilder {

    @Autowired
    private ResourceMappingTool resourceMappingTool;
    @Autowired
    private FundConfigs fundConfigs;


    @Override
    public Map<String, Object> build(String uid, String orderNo, Map<String, Object> exts) {
        return null;
    }


    /**
     * 获取可复用资源
     *
     * @param lendTransBo
     * @param resourceNames
     * @return
     */
    protected Map<String, Object> getCommonResources(LendTransBo lendTransBo, List<String> resourceNames) {
        Map<String, Object> resources = resourceMappingTool.selectResource(lendTransBo, resourceNames);
        return resources;
    }

    //查询资金配置中心
    protected LendRule getLendRule(String key) {
        try {
            return this.fundConfigs.getLendRule().get(key);
        } catch (Exception e) {
            log.warn("查询资金配置中心异常,{}", key, e);
            return null;
        }
    }

    protected static String getConfigKey(String bank, String assetId) {
        if (StringUtils.isBlank(bank)) {
            log.warn("获取配置缺失bank字段");
            return null;
        }
        return new StringBuilder(bank).append("-").append(Optional.ofNullable(assetId).orElse(bank)).toString();
    }

}
