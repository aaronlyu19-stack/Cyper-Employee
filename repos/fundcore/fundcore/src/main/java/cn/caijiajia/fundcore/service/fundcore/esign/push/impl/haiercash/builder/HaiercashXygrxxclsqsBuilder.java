package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.haiercash.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2022-05-25.
 */
@Service
@ESignTemplateCode(value = {"HAIERCASH.xygrxxclsqs","HAIERCASH.xygrxxclsqs_zd"})
public class HaiercashXygrxxclsqsBuilder extends HaiercashBaseBuilder {

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userIdNo",
                "signDay"
        );
        return getCommonResources(lendTransBo, resourceNames);
    }
}