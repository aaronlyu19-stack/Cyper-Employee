package cn.sunline.cls.own.surface.api.trade;

import cn.sunline.cls.own.surface.api.trade.protocol.InitiativeDeductReq;
import cn.sunline.cls.own.surface.api.trade.protocol.InitiativeDeductResp;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
/** 
 * <p>主动还款</p>
 * @version 1.0 2017年4月14日 Zcoup 修改内容:初版
 */ 
public interface InitiativeDeductSurface {

	/** 
	 * <p>
	 * 查询CLS_LOAN : 主动扣款列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsAutoChargeLoanList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 主动扣款内的 数据
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	InitiativeDeductResp queryOne(String billNo) throws Exception;
	/** 
	 * <p>
	 * 主动扣款内的 数据
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	InitiativeDeductResp queryClsLoanReq(String billNo) throws Exception;
	/**
	 * 查询主动划扣历史列表数据
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryDeductHisPaging(FetchRequest request) throws Exception;
	/**
	 * 查询选择银行卡信息数据
	 * @param request
	 * @return
	 */
	FetchResponse<?> queryCards(FetchRequest request) throws Exception;
	
	/**
	 * 划扣保存
	 * @param param
	 * @throws Exception
	 */
	void save(InitiativeDeductReq param) throws Exception;
    
}
