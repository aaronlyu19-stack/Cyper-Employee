package cn.sunline.cls.param.surface;

import java.util.List;
import java.util.Map;

import cn.sunline.cls.param.def.FundPartner;
import cn.sunline.cls.param.surface.api.protocol.item.FundPartnerItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/**
 * <p>
 * 资金合作方
 * </p>
 */
public interface IFundPartnerSurface {

/*
	*//**
	 * 查询资金合作方列表分页数据
	 * 
	 * @param fundPartner
	 * @param pageInfo
	 * @return
	 */
	FetchResponse queryFundPartnerList(FetchRequest request);
	/**
	 * 根据资金合作方代码查询
	 * @param fundPartnerCd
	 * @return
	 */
	FundPartner queryByFundPartnerCd(String fundPartnerCd);
	/**
	 * 新增资金合作方保存
	 * @param fundPartner
	 */
	void addFundPartner(FundPartnerItem param);
	/**
	 * 修改资金合作方
	 * @param fundPartner
	 */
	void edit(FundPartnerItem fundPartner);

	/**
	 * 根据资金合作方代码批量删除记录
	 * @param mulctTableCds
	 */
	void del(List<String> fundPartnerCds);
	/**
	 * 查询所有的资金合作方数据，生成map集合
	 * @return
	 */
	Map<String, String> getSelectFundPartnerData();
	/**
	 * 根据资金合作方代码查询,初始化修改数据
	 * @param fundPartnerCd
	 * @return
	 */
	FundPartnerItem queryFundPartnerItemForEdit(String fundPartnerCd);
	
}
