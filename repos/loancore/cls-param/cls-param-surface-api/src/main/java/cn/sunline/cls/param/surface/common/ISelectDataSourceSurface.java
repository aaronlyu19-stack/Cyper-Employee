package cn.sunline.cls.param.surface.common;

import java.util.Map;

/**
 * 参数选择框数据源接口
 * @author hhb
 *
 */
public interface ISelectDataSourceSurface {

	/**
	 * 查询所有的资金计划数据，生成map集合
	 * @return
	 */
	Map<String, String> getSelectFundPlanData();

	/**
	 * 根据产品编号获取余额成分，生成map集合
	 * 若无产品编号传入，则加载固定余额成分列表
	 * @param productCd
	 * @return
	 */
	Map<String, String> getSelectBnpsDataByProductCode(String productCd);

	/**
	 * 获取保障服务方code、name的map对象
	 * @return
	 */
	Map<String, String> getGuarPartnerCodeNameMap();
	
}
