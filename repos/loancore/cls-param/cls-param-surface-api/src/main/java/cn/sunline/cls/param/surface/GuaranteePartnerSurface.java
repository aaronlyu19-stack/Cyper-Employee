package cn.sunline.cls.param.surface;

import java.util.Map;

import cn.sunline.cls.param.def.GuaranteePartner;
import cn.sunline.cls.param.surface.api.protocol.item.GuaranteePartnerItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/**
 * <p>
 * 保障服务方
 * </p>
 */
public interface GuaranteePartnerSurface {

	 /**
	 * 查询保障服务方数据
	 * 
	 * @param fundPartner
	 * @param pageInfo
	 * @return
	 */
	FetchResponse queryGuaranteePartnerList(FetchRequest request);
	/**
	 * 根据保障服务方代码代码查询
	 * @param fundPartnerCd
	 * @return
	 */
	GuaranteePartnerItem queryByGuaranteePartnerEdit(String guarPartnerCd);
	/**
	 * 新增保障服务方保存
	 * @param fundPartner
	 */
	void addByGuaranteePartner(GuaranteePartnerItem item);
	/**
	 * 修改保障服务方
	 * @param fundPartner
	 */
	void edit(GuaranteePartnerItem  guaranteePartner);

	/**
	 * 根据保障服务方代码批量删除记录
	 * @param mulctTableCds
	 */
	void del(String[] guarPartnerCds);
	/**
	 * 查询所有的保障服务方数据，生成map集合
	 * @return
	 *//*
	Map<String, String> getSelectFundPartnerData();
	*//**
	 * 根据保障服务方代码查询,初始化修改数据
	 * @param fundPartnerCd
	 * @return
	 */

//	Boolean checkPartnerCd(String guarPartnerCd);
	
	GuaranteePartner queryByGuaranteePartnerCd(String guarPartnerCd);
	/** 
     * <p>获取保障服务方code、name的map对象</p>
     * <p>date：2017年6月13日上午11:43:13</p>
     * @author Zcoup
     * @return
     */
    Map<String, String> getGuarPartnerCodeNameMap();
}
