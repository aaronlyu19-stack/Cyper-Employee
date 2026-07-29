package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.haiercash.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by huangshimin on 2022-05-25.
 */
@Service
@ESignTemplateCode(value = {"HAIERCASH.xyyhgrdzzhfwxy","HAIERCASH.xyyhgrdzzhfwxy_zd"})
public class HaiercashXyyhgrdzzhfwxyBuilder extends HaiercashBaseBuilder {

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        return new HashMap<>();
    }
}