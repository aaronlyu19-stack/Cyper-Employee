package cn.sunline.cls.param.surface.impl;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.param.def.MerchantPlanSub;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.IMerchantSurface;
import cn.sunline.cls.param.surface.MerchantPlanSubSurface;
import cn.sunline.cls.param.surface.api.protocol.item.MerchantPlanSubItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


@Service
@Transactional
public class MerchantPlanSubSurfaceImpl implements MerchantPlanSubSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ParameterFacility facility;
	@Autowired
	private IMerchantSurface merchantSurface;
	
	
	@Override
	public FetchResponse<?> queryMerchantPlanList(FetchRequest request) {
		List<MerchantPlanSub> list = new ArrayList<>();
		Map<String, MerchantPlanSub> map = facility.startWithRetrieveParameter(request.getParameter("merchantPlanCd"), MerchantPlanSub.class);
		if (null != map) {
            for (Map.Entry<String, MerchantPlanSub> entry : map.entrySet()) {
                // 筛选
                String merchantCd = entry.getValue().merchantCd.split("\\|")[entry.getValue().merchantCd.split("\\|").length-1];
                if (!(merchantCd.contains(request.getParameter("merchantCd").trim())))
                    continue;
                // 筛选通过转换对象并添加返回
                list.add(entry.getValue());
            }
        }
		int startRow = (request.getPage()-1)*request.getPageSize();
        int endRow = startRow + request.getPageSize() ;
        endRow = endRow > list.size() ? list.size() : endRow;
        FetchResponse fetch=new FetchResponse<>();
        fetch.setRows(list.subList(startRow, endRow));
        fetch.setTotal(list.size());
		return fetch;
	}
	@Override
	public MerchantPlanSub queryByMerchantPlanConfigItemCd(String channelCd) {
		return facility.retrieveParameterObject(channelCd, MerchantPlanSub.class);

	}
	@Override
	public void save(Map<String, String> config) {
		logger.debug("新增商户计划配置参数:[{}]");
		MerchantPlanSub cm = fromMapConvertConfig(config, true);

		facility.addNewParameter(cm.merchantCd, cm.merchantCd, cm);
	}
	
	private MerchantPlanSub fromMapConvertConfig(Map<String, String> config, boolean isAdd) {
		MerchantPlanSub cm = new MerchantPlanSub();
		cm.merchantPlanCd = config.get("merchantPlanCd");
		if (isAdd) {
			cm.merchantCd = config.get("merchantPlanCd") + Constants.PRODUCT_CD_SPLIT + config.get("merchantCd");
		} else {
			cm.merchantCd = config.get("merchantCd");
		}
		cm.merchantName = config.get("merchantCd");
		cm.commissionRate = config.get("commissionRate");
		cm.securityDeposit = config.get("securityDeposit");
		cm.discountRate = config.get("discountRate");
		cm.balanceMethod = config.get("balanceMethod");
		cm.settleFlag = config.get("settleFlag");
		cm.cooperatingState =config.get("cooperatingState");
		return cm;
	}
	
	@Override
	public void edit(Map<String, String> config) {
		MerchantPlanSub cm = fromMapConvertConfig(config, false);
		facility.updateParameterObject(cm.merchantCd, cm.merchantCd, cm);
	}
	@Override
	public String[] del(List<String> merchantPlanCds) {
		String[] merchantCds = new String[merchantPlanCds.size()];
		Map<String, MerchantPlanSub> map;
		if (merchantPlanCds.get(0).indexOf(Constants.PRODUCT_CD_SPLIT) != -1) {
			map = facility.startWithRetrieveParameter(merchantPlanCds.get(0), MerchantPlanSub.class);
		} else {
			map = facility.startWithRetrieveParameter(merchantPlanCds.get(0) + Constants.PRODUCT_CD_SPLIT,
					MerchantPlanSub.class);
		}
		if (map.keySet().size() > 0 && merchantPlanCds != null) {
			for (String string : map.keySet()) {
				logger.debug("删除商户配置参数:[{}]", string);
				facility.deleteParameterObject(string, MerchantPlanSub.class);
			}
		} else {
			logger.debug("没有要删除的商户配置参数...");
		}
		return merchantCds;
	}
	@Override
	public MerchantPlanSubItem queryMerchantPlanConfigItemForEdit(String merchantCd) {
		MerchantPlanSub merchantPlanConfig = queryByMerchantPlanConfigItemCd(merchantCd);
		MerchantPlanSubItem merchantPlanConfigItem = new MerchantPlanSubItem();
		setValue(merchantPlanConfig, merchantPlanConfigItem);
		return merchantPlanConfigItem;
	}
	
	private void setValue(MerchantPlanSub merchantPlanConfig, MerchantPlanSubItem merchantPlanConfigItem) {
		merchantPlanConfigItem.setMerchantCd(merchantPlanConfig.merchantCd);
		merchantPlanConfigItem.setMerchantName(merchantPlanConfig.merchantName);
		merchantPlanConfigItem.setBalanceMethod(merchantPlanConfig.balanceMethod);
		merchantPlanConfigItem.setSettleFlag(merchantPlanConfig.settleFlag);
		merchantPlanConfigItem.setCommissionRate(merchantPlanConfig.commissionRate);
		merchantPlanConfigItem.setCooperatingState(merchantPlanConfig.cooperatingState);
		merchantPlanConfigItem.setSecurityDeposit(merchantPlanConfig.securityDeposit);
		merchantPlanConfigItem.setDiscountRate(merchantPlanConfig.discountRate);
	}
	@Override
	public Map<String, String> getUnSelectMerchant(String merchantPlanCd) {
		Map<String, String> allMap = merchantSurface.getMerchantCodeAndNameMap();
		Map<String, MerchantPlanSub> selectedMap = facility.startWithRetrieveParameter(merchantPlanCd,
				MerchantPlanSub.class);
		Set<String> allSet = allMap.keySet();
		Set<String> newSet = new HashSet<>();
		for (String string : selectedMap.keySet()) {
			newSet.add(string.split("\\" + Constants.PRODUCT_CD_SPLIT)[1]);
		}
		allSet.removeAll(newSet);
		// for (String string : allMap.keySet()) {
		// if(!allSet.contains(string)){
		//
		// }
		// }
		return allMap;
	}

	private MerchantPlanSubItem itemFromMapConvertConfig(MerchantPlanSub mps, boolean isAdd) {
		MerchantPlanSubItem cm = new MerchantPlanSubItem();
		cm.merchantPlanCd = mps.merchantPlanCd;
		if (isAdd) {
			cm.merchantCd = mps.merchantPlanCd + Constants.PRODUCT_CD_SPLIT + mps.merchantCd;
		} else {
			cm.merchantCd = mps.merchantCd;
		}
		cm.merchantName = mps.merchantName;
		cm.commissionRate = mps.commissionRate;
		cm.securityDeposit = mps.securityDeposit;
		cm.discountRate = mps.discountRate;
		cm.balanceMethod = mps.balanceMethod;
		cm.settleFlag = mps.settleFlag;
		cm.cooperatingState =mps.cooperatingState;
		return cm;
	}
	
}
