package cn.sunline.cls.param.surface;
//package cn.sunline.cls.param.surface;
//
//import java.util.Map;
//
//import cn.sunline.cls.param.surface.api.protocol.item.FundPlanItem;
//import cn.sunline.cls.param.surface.api.protocol.item.FundPlanSubItem;
//import cn.sunline.common.shared.query.FetchRequest;
//import cn.sunline.common.shared.query.FetchResponse;
//
///**
// * <p>
// * 资金计划
// * </p>
// */
//public interface IFundPlanSurface {
//
//	/**
//	 * 查询所有的资金计划数据，生成map集合
//	 * @return
//	 */
//	Map<String, String> getSelectFundPlanData();
//
//	/**
//	 *
//	 * @param request
//	 * @param clazz
//	 * @return
//	 */
//	FetchResponse<?> queryblockCodeList(FetchRequest request,Class<?> clazz);
//
//	/**
//	 * <p>保存资金计划</p>
//	 * <p>date：2017年6月19日下午2:34:44</p>
//	 * @author Zcoup
//	 * @param item
//	 */
//	void save(FundPlanItem item);
//
//	/**
//	 * <p>修改资金计划</p>
//	 * <p>date：2017年6月19日下午2:35:02</p>
//	 * @author Zcoup
//	 * @param item
//	 */
//	void edit(FundPlanItem item);
//
//	/**
//	 * <p>删除资金计划</p>
//	 * <p>date：2017年6月19日下午2:35:17</p>
//	 * @author Zcoup
//	 * @param codes
//	 */
//	void del(String[] codes);
//
//	/**
//	 * <p>根据资金计划code查询</p>
//	 * <p>date：2017年6月19日下午2:35:32</p>
//	 * @author Zcoup
//	 * @param fundPlanCd
//	 * @return
//	 */
//	FundPlanItem queryByFundPlanCd(String fundPlanCd);
//
//	/**
//	 * <p>校验资金计划代码是否唯一</p>
//	 * <p>date：2017年6月19日下午2:35:58</p>
//	 * @author Zcoup
//	 * @param fundPlanCd
//	 * @return
//	 */
//	Boolean isFundPlanCdOccupied(String fundPlanCd);
//
//	/**
//	 * <p>获取该资金计划未配置的资金方map集合</p>
//	 * <p>date：2017年6月19日下午2:36:26</p>
//	 * @author Zcoup
//	 * @param fundPlanCd
//	 * @return
//	 */
//	Map<String, String> getUnselectFundPartnerMap(String fundPlanCd);
//
//	// ===================配置代码===================
//	/**
//	 * <p>资金计划配置表格数据获取</p>
//	 * <p>date：2017年6月19日下午2:37:26</p>
//	 * @author Zcoup
//	 * @return
//	 */
//	FetchResponse<?> queryFundPlanSub(FetchRequest request,String fundPlanCd);
//
//	/** 
//	 * <p>保存资金计划配置数据</p>
//	 * <p>date：2017年6月19日下午2:38:08</p>
//	 * @author Zcoup
//	 * @param item
//	 * @param fundPlanCd
//	 * @return
//	 */
//	String saveSub(FundPlanSubItem item, String fundPlanCd);
//	
//	/** 
//	 * <p>修改资金计划配置数据</p>
//	 * <p>date：2017年6月19日下午2:38:28</p>
//	 * @author Zcoup
//	 * @param item
//	 * @return
//	 */
//	String editSub(FundPlanSubItem item);
//	
//	/** 
//	 * <p>删除资金计划配置数据</p>
//	 * <p>date：2017年6月19日下午2:38:50</p>
//	 * @author Zcoup
//	 * @param codes
//	 * @return
//	 */
//	String[] delSub(String[] codes);
//	
//	/** 
//	 * <p>检查资金计划配置数据code唯一性</p>
//	 * <p>date：2017年6月19日下午2:39:13</p>
//	 * @author Zcoup
//	 * @param fundPlanCd
//	 * @param fundPartnerCd
//	 * @return
//	 */
//	Boolean isSubOccupied(String fundPlanCd, String fundPartnerCd);
//	
//}
