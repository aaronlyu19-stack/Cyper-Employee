package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.yillion.builder;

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
 * 亿联协议构造器基类
 *
 * @Author wangjingyuan
 * @Date 2020/5/18 2:19 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.YILLION)
public abstract class YillionBaseBuilder implements ContractBuilder {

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
