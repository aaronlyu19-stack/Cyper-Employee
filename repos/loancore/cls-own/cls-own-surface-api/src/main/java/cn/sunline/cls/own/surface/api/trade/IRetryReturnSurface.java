package cn.sunline.cls.own.surface.api.trade;

import java.util.List;

import cn.sunline.cls.own.surface.api.trade.protocol.TradeLoanManagerReq;
import cn.sunline.cls.own.surface.api.trade.protocol.TradeLoanManagerResp;
import cn.sunline.dbs.PageInfo;

/**
 * <p>
 * TODO 完善类描述：退货管理api
 * </p>
 *
 * @version 1.0 2017/4/17 yangwq 修改内容:初版
 */
public interface IRetryReturnSurface {
	
	/**
	 * 页面列表数据
	 * @return
	 */
	PageInfo<TradeLoanManagerResp> queryRetryReturnListData(TradeLoanManagerReq param,PageInfo<TradeLoanManagerResp> pageInfo);
	
	/**
	 * 批量退货重提
	 * @param regIds
	 */
	void retryReturn(List<String> regIds);
	
	
}
