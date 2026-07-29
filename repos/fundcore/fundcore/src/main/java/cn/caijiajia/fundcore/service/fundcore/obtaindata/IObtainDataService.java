package cn.caijiajia.fundcore.service.fundcore.obtaindata;

import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.bo.obtaindata.TemplateAndParamKey;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import com.alibaba.fastjson.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * 体系取数Service
 *
 * @Author wangjingyuan
 * @Date 2019-05-13 16:30
 * @Version 1.0
 **/
public interface IObtainDataService {

    /**
     * 体系化取数
     *
     * @param bank
     * @param obtainType
     * @param initParams
     * @return
     */
    JSONObject obtainData(String bank, ObtainTypeEnum obtainType, Map<String, Object> initParams);

    /**
     *
     * @param bank
     * @param templateAndParamKeys 策略返回的取数模板
     * @param obtainType
     * @param initParams
     * @return
     */
    JSONObject obtainData(String bank, List<TemplateAndParamKey> templateAndParamKeys, ObtainTypeEnum obtainType, Map<String, Object> initParams);

    JSONObject obtainData(List<ObtainDateExpressionBo> obtainDateExpressionBos,Object processObject);

    JSONObject obtainDate(String bank,ObtainTypeEnum obtainTypeEnum,Object processObject);
}
