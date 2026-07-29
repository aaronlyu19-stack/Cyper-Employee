package cn.sunline.cls.param.surface.impl.common;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.def.FundPlan;
import cn.sunline.cls.param.def.GuaranteePartner;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.common.ISelectDataSourceSurface;

/**
 * 参数选择框数据源接口实现
 *
 */
@Service
public class SelectDataSourceSurfaceImpl implements ISelectDataSourceSurface {
	
	@Autowired
	private ParameterFacility parameterFacility;

	/* (non-Javadoc)
	 * @see cn.sunline.cls.param.surface.common.ISelectDataSourceSurface#getSelectFundPlanData()
	 */
	@Override
	public Map<String, String> getSelectFundPlanData() {
		Map<String, String> res = new LinkedHashMap<String, String>();
		List<FundPlan> list = parameterFacility.retrieveParameterObjectList(FundPlan.class);
		for (FundPlan fp : list) {
			res.put(fp.fundPlanCd, fp.fundPlanName);
		}
		return res;
	}

	@Override
	public Map<String, String> getSelectBnpsDataByProductCode(String productCd) {
		Map<String, String> res = new LinkedHashMap<String, String>();
		//关联产品自定义余额成分
		if (productCd != null && productCd != "") {
			Product product = parameterFacility.retrieveParameterObject(productCd, Product.class);
			if (product != null && product.serviceFeeDeclare != null) {
				for (Entry<String, String> entry : product.serviceFeeDeclare.entrySet()) {
					res.put(entry.getKey(), entry.getValue());
				}
			}
		}
		//固定余额成分列表
		for(String key:BucketConstants.bnps){
			res.put(key, BucketConstants.bnpNameMap.get(key));
		}
		return res;
	}

	/* (non-Javadoc)
	 * @see cn.sunline.cls.param.surface.common.ISelectDataSourceSurface#getGuarPartnerCodeNameMap()
	 */
	@Override
	public Map<String, String> getGuarPartnerCodeNameMap() {
		Map<String, String> map = new LinkedHashMap<String, String>();
        List<GuaranteePartner> list = parameterFacility.retrieveParameterObjectList(GuaranteePartner.class);
        if (null != list) {
            for (GuaranteePartner gua : list) {
                map.put(gua.guarPartnerCd, gua.guarPartnerName);
            }
        }
        return map;
	}

}
