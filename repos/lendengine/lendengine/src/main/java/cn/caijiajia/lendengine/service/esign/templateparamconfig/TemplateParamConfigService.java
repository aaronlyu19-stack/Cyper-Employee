package cn.caijiajia.lendengine.service.esign.templateparamconfig;

import cn.caijiajia.lendengine.service.impl.esign.templateparamconfig.EsignTemplateParamConfig;

import java.util.List;

/**
 * @author: handian
 * @Date: 2021/10/12 5:59 下午
 * @Description:
 */
public interface TemplateParamConfigService {

    /**
     * 根据协议模板编号查询
     *
     * @param tempCode
     * @return
     */
    List<EsignTemplateParamConfig> getEsignTemplateParamConfigByTempCode(String tempCode);

}
