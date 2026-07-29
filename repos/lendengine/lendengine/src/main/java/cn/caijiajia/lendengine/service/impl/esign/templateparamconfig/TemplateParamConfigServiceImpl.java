package cn.caijiajia.lendengine.service.impl.esign.templateparamconfig;

import cn.caijiajia.lendengine.domain.TEsignTemplateParamConfig;
import cn.caijiajia.lendengine.domain.TEsignTemplateParamConfigExample;
import cn.caijiajia.lendengine.mapper.EsignTemplateParamConfigMapper;
import cn.caijiajia.lendengine.service.esign.templateparamconfig.TemplateParamConfigService;
import cn.caijiajia.lendengine.util.ConvertUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: handian
 * @Date: 2021/10/12 6:00 下午
 * @Description:
 */
@Service
public class TemplateParamConfigServiceImpl implements TemplateParamConfigService {

    @Autowired
    private EsignTemplateParamConfigMapper esignTemplateParamConfigMapper;
    @Autowired
    private ModelMapper modelMapper;

    @Override
    public List<EsignTemplateParamConfig> getEsignTemplateParamConfigByTempCode(String tempCode) {
        if (StringUtils.isBlank(tempCode)) {
            return Lists.newArrayList();
        }
        TEsignTemplateParamConfigExample example = new TEsignTemplateParamConfigExample();
        example.createCriteria().andTemplateCodeEqualTo(tempCode);
        List<TEsignTemplateParamConfig> tEsignTemplateParamConfigs = esignTemplateParamConfigMapper.selectByExample(example);
        return ConvertUtils.convertByMapper(tEsignTemplateParamConfigs, EsignTemplateParamConfig.class, modelMapper);
    }
}
