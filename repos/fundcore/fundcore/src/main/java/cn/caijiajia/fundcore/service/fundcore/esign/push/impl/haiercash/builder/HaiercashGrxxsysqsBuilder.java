package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.haiercash.builder;

import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2021-12-21.
 */
@Service
@ESignTemplateCode(value = {"HAIERCASH.grxxsysqs","HAIERCASH.grxxsysqs_zd"})
public class HaiercashGrxxsysqsBuilder extends HaiercashBaseBuilder {

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "signDay"
        );
        Map<String, Object> commonResources = getCommonResources(lendTransBo, resourceNames);


        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        JSONObject respJson = creditResult.getRespJson();


        // 海尔消金的放款合作方
        commonResources.put("unionLender", respJson.getString("unionLender"));

        return commonResources;
    }
}
