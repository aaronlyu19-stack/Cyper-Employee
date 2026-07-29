package cn.caijiajia.fundcore.service.fundcore.esign.push.impl;

import cn.caijiajia.fundcore.bo.config.EsignParamsExpressionBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.enums.FetchEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.builder.ContractBuilderAdapter;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.google.common.collect.Maps;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.ContractConstant.*;

public class DefaultEsignBaseBuilder extends ContractBuilderAdapter {
    @Autowired
    protected ResourceMappingTool resourceMappingTool;

    @Autowired
    private ESignConfigs eSignConfigs;

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo) {
        return resourceMappingTool.selectResource(lendTransBo, getResourceNames());
    }

    protected List<String> getResourceNames() {
        return Lists.newArrayList(USER_NAME, USER_ID_NO, USER_MOBILE, USER_EMAIL,SIGN_DAY);
    }

    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, String templateCode) {
        // used to save all esign parameter values
        Map<String, Object> params = Maps.newHashMap();
        if (StringUtils.isBlank(templateCode) || eSignConfigs.getEsignParams().get(templateCode) == null) {
            return params;
        }
        // used to save all related template code
        LinkedHashSet<String> esignCodeSet = new LinkedHashSet<>();
        recursiveFindRelatedTemplateCodes(templateCode, esignCodeSet);
        reorder(esignCodeSet, templateCode);
        for (String esignCode : esignCodeSet) {
            buildParams(params, lendTransBo, esignCode);
        }
        return params;
    }

    // check template code and save to the templateCodes recursively
    private void recursiveFindRelatedTemplateCodes(String templateCode, LinkedHashSet<String> esignCodeSet) {
        if (esignCodeSet.contains(templateCode)) {
            return ;
        }
        esignCodeSet.add(templateCode);
        // get the esign params configuration from the esignConfigs
        EsignParamsExpressionBo esignParamsExpressionBo = eSignConfigs.getEsignParams().get(templateCode);
        if (esignParamsExpressionBo != null && CollectionUtils.isNotEmpty(esignParamsExpressionBo.getContainTemplateCode())) {
            for (String esignCode : esignParamsExpressionBo.getContainTemplateCode()) {
                recursiveFindRelatedTemplateCodes(esignCode, esignCodeSet);
            }
        }
    }

    private void reorder(LinkedHashSet<String> esignCodeSet, String templateCode) {
        if (esignCodeSet.size() > 1) {
            // this is to put the original template code at the end
            esignCodeSet.remove(templateCode);
            esignCodeSet.add(templateCode);
        }
    }

    private void buildParams(Map<String, Object> params, LendTransBo lendTransBo, String templateCode) {
        // get the esign params configuration from the esignConfigs
        EsignParamsExpressionBo esignParamsExpressionBo = eSignConfigs.getEsignParams().get(templateCode);
        // common params are obtained from resourceMappingTool and save the params
        if (CollectionUtils.isNotEmpty(esignParamsExpressionBo.getCommonParams())) {
            Map<String, Object> commonParams = resourceMappingTool.selectResource(lendTransBo, esignParamsExpressionBo.getCommonParams());
            params.putAll(commonParams);
        }
        // the expression params are obtained by parsing
        if (CollectionUtils.isNotEmpty(esignParamsExpressionBo.getParamsExpressionBo())) {
            boolean containObtainType = esignParamsExpressionBo.getParamsExpressionBo().stream().anyMatch(expressionBo -> expressionBo.getFetchEnum() == FetchEnum.OBTAIN);
            if (containObtainType) {
                Assert.notNull(esignParamsExpressionBo.getObtainTypeEnum(), "包含取数类型，业务取数枚举不能为空");
            }
            String obtainType = Optional.ofNullable(esignParamsExpressionBo.getObtainTypeEnum()).map(ObtainTypeEnum::getCode).orElse("");
            // todo 无用的取数
            JSONObject jsonObject = obtainDataFlowService.obtainData(String.join(lendTransBo.getBank() + "/" + obtainType), esignParamsExpressionBo.getParamsExpressionBo(), esignParamsExpressionBo.getObtainTypeEnum(), lendTransBo);
            params.putAll(jsonObject);
        }
    }
}
