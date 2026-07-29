package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xianbank.builder;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.builder.ContractBuilder;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2020-08-17.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XIANBANK)
public class XianBankBaseBuilder implements ContractBuilder {

    @Autowired
    private ResourceMappingTool resourceMappingTool;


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

}
