package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.impl;

import cn.caijiajia.fundcore.bo.obtaindata.DynamicObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.enums.obtaindata.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.AbstractObtainDataTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * MYSQL类型取数服务实现
 *
 * @author 黄士民
 * @date 2025/11/22
 */
@Slf4j
@Service
public class MysqlObtainDataTypeService extends AbstractObtainDataTypeService {

    @Override
    public String supportType() {
        return ObtainTypeEnum.MYSQL.name();
    }

    @Override
    protected Object doObtainData(DynamicObtainDataBo dynamicObtainDataBo, ObtainParamBo obtainParamBo, String uid, String bank) {
        String spelExpression = dynamicObtainDataBo.getSpelExpression();
        Object result = springHelper.request(spelExpression, obtainParamBo);
        return result;
    }
}