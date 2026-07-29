package cn.sunline.cls.base.surface.common;

import java.util.Map;

/**
 * 获取选择框数据源接口
 *
 */
public interface SelectDataBaseSourceSurface {

	/**
	 * 获取调账期数Select数据
	 * @param billNo
	 * @return
	 */
	Map<String, String> getTermSelectMapData(String billNo);

	/**
	 * 获取借据的自定义费项
	 * @param billNo
	 * @return
	 */
	Map<String, String> getCodeSelectMapData(String billNo);

}
