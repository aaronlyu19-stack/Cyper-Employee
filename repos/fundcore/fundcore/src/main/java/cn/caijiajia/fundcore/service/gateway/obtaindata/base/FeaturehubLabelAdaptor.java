package cn.caijiajia.fundcore.service.gateway.obtaindata.base;

import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Created by huangshimin on 2020-08-24.
 */
@Slf4j
@Component
public class FeaturehubLabelAdaptor {

    @Autowired
    private FeatureQueryApiAdaptor featureQueryApiAdaptor;


    /**
     * 通过标签平台取数
     *
     * @param idType      索引字段。
     * @param identifier  索引字段的值
     * @param featureList 标签值
     * @return
     */
    public List<Map<String, String>> obtainDataByFeaturehub(String idType, String identifier, String featureList) {
         return featureQueryApiAdaptor.listObtainDataByFeaturehub(idType, identifier, featureList);
    }


    /**
     *  计算后的返回值，无需在网关脚本做计算
     * @param idType
     * @param identifier
     * @param feature
     * @return
     */
    public String obtainDataByFeaturehubV2(String idType, String identifier, String feature) {
        return featureQueryApiAdaptor.getObtainDataByFeaturehub(idType, identifier, feature);
    }

    private String covertLabel(List<Map<String, String>> labelList, String label) {
        return CollectionUtils.isNotEmpty(labelList) && !Strings.isNullOrEmpty(labelList.get(0).get(label)) ? labelList.get(0).get(label) : "";
    }


}
