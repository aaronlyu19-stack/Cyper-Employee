package cn.sunline.cls.param.surface;

import cn.sunline.cls.param.surface.api.protocol.item.OrganizationItem;

/**
 * 参数机构服务接口
 * @author chenpengyu 13526652680
 * 2017年2月23日 上午11:46:42
 */
public interface IOrgSurface {
	
	/**
	 * 查询机构
	 * @author chenpengyu 13526652680
	 * 2017年3月3日 下午2:59:24
	 * @return
	 */
    OrganizationItem getOrg();
	
	/**
	 * 保存和更新机构
	 * @author chenpengyu 13526652680
	 * 2017年3月3日 下午2:59:32
	 * @param org
	 */
	void edit(OrganizationItem item);
	
}
