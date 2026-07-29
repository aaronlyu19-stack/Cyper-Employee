package cn.sunline.cls.param.surface;

import cn.sunline.cls.param.def.MerchantPlanSub;
import cn.sunline.cls.param.surface.api.protocol.item.MerchantPlanSubItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 商户计划配置配置
 * </p>
 */
public interface MerchantPlanSubSurface {

	/**
	 * 查询商户计划配置列表分页数据
	 * 
	 * @param merchantPlan
	 * @param pageInfo
	 * @return
	 */
	FetchResponse<?> queryMerchantPlanList(FetchRequest request);

	/**
	 * 根据商户计划配置代码查询此商户是否可用
	 * 
	 * @param channelCd
	 * @return 
	 * @return
	 */
	 MerchantPlanSub queryByMerchantPlanConfigItemCd(String id);

	/**
	 * 新增商户计划配置保存
	 * 
	 * @param merchantPlan
	 */
	void save(Map<String, String> config);

	/**
	 * 修改商户计划配置
	 * 
	 * @param merchantPlan
	 */
	void edit(Map<String, String> config);

	/**
	 * 根据商户计划配置代码批量删除记录
	 * 
	 * @param mulctTableCds
	 */
	String[] del(List<String> merchantPlanCds);


	/**
	 * 根据商户计划配置代码查询,初始化修改数据
	 * 
	 * @param channelCd
	 * @return
	 */
	MerchantPlanSubItem queryMerchantPlanConfigItemForEdit(String channelCd);
	/***
	 * 根据商户计划的ID查询未选中的商户
	 */ 
	Map<String, String> getUnSelectMerchant(String merchantPlanCd);

}
