package cn.sunline.cls.base.surface.audit;

import java.util.Map;

import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * 调账审核接口
 * </p>
 * @version 1.0 2019-07-13 修改内容:初版
 */ 
public interface ClsTxnAdjRegSurface {

	/** 
	 * <p>
	 * 调账审核主页面信息加载
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsTxnAdjRegList(FetchRequest request) throws Exception;

	/**
	 * 根据借据号查询调账信息,申请信息,和原审核信息,以及客户编号
	 * @param txnAdjId
	 * @return
	 */
	Map<String, String> queryRecDetail(String txnAdjId);

	/**
	 * 调账审核保存
	 * @param item
	 */
	void saveTxnAdjRegAudit(ClsTxnAdjReg item);

}
