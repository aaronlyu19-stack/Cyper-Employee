package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.haiercash.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2021-12-21.
 */
@Service
@ESignTemplateCode(value = {"HAIERCASH.fxskqcnh","HAIERCASH.fxskqcnh_zd","HAIERCASH.ZHXxfxdfwyhsyxy","HAIERCASH.ZHXfxskqcnh"
        ,"HAIERCASH.ZHXgrxxsysqs","HAIERCASH.ZHXgrzxdxxcxsysqs","HAIERCASH.ZHXpfsjhsmrzbdsqs"
        ,"HAIERCASH.ZHXpfgrsqs","HAIERCASH.ZHXpfgrsqszx","HAIERCASH.ZHXxygrxxclsqs","HAIERCASH.ZHXxygrdzzhfwxy","HAIERCASH.ZHXxygrzxcxsqs"})
public class HaiercashFxskqcnhBuilder extends HaiercashBaseBuilder {

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userIdNo",
                "userMobile",
                "signDay"
        );
        return getCommonResources(lendTransBo, resourceNames);
    }
}


