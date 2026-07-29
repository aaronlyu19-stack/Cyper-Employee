package cn.sunline.cls.own.surface.api.loanInq;

import cn.sunline.cls.own.surface.api.loanInq.protocol.RePostingReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.RePostingResp;
import cn.sunline.dbs.PageInfo;

/**
 * 重入账
 * @author chenpengyu 13526652680
 * 2017年5月24日 上午11:55:53
 */
public interface IRePostingSurface {
	
	/**
	 * 获取数据
	 */
	PageInfo<RePostingResp> queryRepostingPaging(RePostingReq queryParam, PageInfo<RePostingResp> pageInfo);
	
	/**
	 * 重入账
	 */
	void rePosting(String orderIds);
	
	
}
