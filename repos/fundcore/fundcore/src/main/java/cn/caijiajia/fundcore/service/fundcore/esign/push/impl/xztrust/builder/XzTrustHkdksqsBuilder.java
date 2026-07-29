package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xztrust.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 西藏信托-还款代扣授权书
 */
@Slf4j
@Service
@ESignTemplateCode(value = "xzxt.hkdksqs")
public class XzTrustHkdksqsBuilder extends XzTrustBaseBuilder{
    /**
     * @param lendTransBo
     * @param exts
     * @return
     */
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "loanNo",
                "userName",
                "userIdNo",
                "contactAddr",
                "repayCardName",
                "repayCardNo",
                "signDay"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        resources.put("contractNoNew",resources.get("loanNo"));
        return resources;
    }
}
