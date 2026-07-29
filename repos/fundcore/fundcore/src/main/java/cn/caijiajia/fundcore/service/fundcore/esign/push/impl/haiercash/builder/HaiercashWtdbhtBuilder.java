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
@ESignTemplateCode(value = "HAIERCASH.wtdbht")
public class HaiercashWtdbhtBuilder extends HaiercashBaseBuilder {

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userIdNo",
                "userMobile",
                "principle",
                "stage",
                "repayCardName",
                "repayCardNo",
                "contactAddr",
                "userEmail",
                "signDay"
        );
        Map<String, Object> commonResources = getCommonResources(lendTransBo, resourceNames);

        commonResources.put("loanNo", lendTransBo.getLendForm().getStageOrderNo());
        commonResources.put("orderNo",lendTransBo.getLendForm().getStageOrderNo());

        return commonResources;
    }
}

