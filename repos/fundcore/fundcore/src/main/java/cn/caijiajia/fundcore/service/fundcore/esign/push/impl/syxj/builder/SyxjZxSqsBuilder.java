package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.syxj.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 盛银消金-授权书
 */
@Slf4j
@Service
@ESignTemplateCode(value = "SYCFC.zxsqs")
public class SyxjZxSqsBuilder  extends SyxjBaseBuilder{
    /**
     * @param lendTransBo
     * @param exts
     * @return
     */
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userIdNo",
                "userName",
                "signDay",
                "stage"
        );
        Map<String, Object> resources = getCommonResources(lendTransBo, resourceNames);
        resources.put("contractNoNew", getContractNo(lendTransBo.getDataJson()));
        return resources;
    }

    private String getContractNo(JSONObject dataJson) {
        if (dataJson != null && dataJson.containsKey("applCode")) {
            return dataJson.getString("applCode");
        }
        return "";
    }

}
