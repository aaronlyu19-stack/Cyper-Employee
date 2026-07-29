package cn.sunline.cls.own.surface.api.loanManage;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.surface.api.loanManage.protocol.FiveTierReq;
import cn.sunline.cls.own.surface.api.loanManage.protocol.FiveTierResp;
import cn.sunline.dbs.PageInfo;

/**
 * 五级分类接口
 *
 */
public interface IFiveTierSurface {
	/**
	 * 根据查询条件加载借据的五级分类信息 -- 页面表格查询
	 * @param param
	 * @param pageInfo
	 * @return
	 */
	PageInfo<FiveTierResp> findFiveTierPaging(FiveTierReq param, PageInfo<FiveTierResp> pageInfo);
	
	
	/**
	 * 获取数据
	 * @param billNo
	 * @return ClsLoan
	 */
	FiveTierResp getFiveTier(String billNo);

	/**
	 * 保存贷款信息
	 * @return ClsLoan
	 */
	void save(ClsLoan clsLoan);


	/**
	 * 获取贷款信息
	 * @return ClsLoan
	 */
	ClsLoan getClsLoan(String billNo);
	
	
	/**
	 * 增加合期供信息计
	 * 
	 */
	void addTermAll(PageInfo<ClsTerm> pageInfo);

	/**
	 * 通过借据编号加载期供信息数据
	 * @param billNo
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ClsTerm> queryClsTermListByBillNo(String billNo, PageInfo<ClsTerm> pageInfo);
	
}
