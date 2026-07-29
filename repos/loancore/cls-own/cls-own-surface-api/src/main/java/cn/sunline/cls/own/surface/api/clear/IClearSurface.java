package cn.sunline.cls.own.surface.api.clear;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.dbs.PageInfo;

/**
 * 对账页面
 * @author chenpengyu 13526652680
 * 2017年3月3日 下午4:01:48
 */
public interface IClearSurface {
	
	PageInfo<ClsOrder> qryClearPaging(ClearQueryReq queryParamReq, PageInfo<ClsOrder> pageInfo);
	
	void save(ClsOrder order);
	
}

