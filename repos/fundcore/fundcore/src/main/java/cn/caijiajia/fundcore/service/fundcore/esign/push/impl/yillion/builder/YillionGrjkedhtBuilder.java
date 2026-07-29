package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.yillion.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 个人借款额度合同
 *
 * @Author wangjingyuan
 * @Date 2020/5/18 2:53 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@ESignTemplateCode(value = {"ylyh_grjkedht","ylyxbank_grjkedht"})
public class YillionGrjkedhtBuilder extends YillionBaseBuilder {

    /**
     * @param lendTransBo
     * @param exts
     * @return
     */
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "bankCreditNo",
                "userName",
                "userIdNo",
                "userMobile",
                "signDay"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        resources.put("contractNoNew",resources.get("bankCreditNo").toString());
        return resources;
    }
}
