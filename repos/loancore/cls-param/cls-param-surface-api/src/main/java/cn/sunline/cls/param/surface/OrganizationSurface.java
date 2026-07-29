package cn.sunline.cls.param.surface;

import cn.sunline.cls.param.surface.api.protocol.item.OrganizationItem;

/** 
 * <p>
 * 参数 Surface 接口
 * </p>
 * @version 1.0 2019-05-14 修改内容:初版
 */ 
public interface OrganizationSurface {

	
	
	

	/** 
	 * <p>
	 * 查询机构
	 * </p>
	 * @return
	 * @throws Exception
	 */
	OrganizationItem getOrg() throws Exception;

	/** 
	 * <p>
	 * 保存和更新机构
	 * </p>
	 * @param tmPrmObject
	 * @throws Exception
	 */
	void organizationEdit(OrganizationItem item) throws Exception;

	
}
