package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.haiercfc.builder;

import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 小额诉讼程序适用同意书
 * Created by huangshimin on 2021-07-16.
 */
@Service
@ESignTemplateCode(value = "HAIERCFC.xesscxsytys")
public class HaiercfcXesscxsytysBuilder extends HaiercfcBaseBuilder {

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userIdNo",
                "signDay"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);

        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();

        // 取LP200002返回的合同编号字段
        resources.put("loanNo", lendTransBo.getLendForm().getStageOrderNo());
        // 海尔消金的放款合作方
        resources.put("unionLender", creditResult.getRespJson().get("unionLender"));

        return resources;
    }
}
