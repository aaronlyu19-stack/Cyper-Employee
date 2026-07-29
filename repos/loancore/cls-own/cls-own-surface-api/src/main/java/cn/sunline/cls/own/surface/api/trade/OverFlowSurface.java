package cn.sunline.cls.own.surface.api.trade;

import com.querydsl.core.Tuple;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * CLS_LOAN : 借据信息表 Surface 接口
 * </p>
 * @version 1.0 2019-07-13 修改内容:初版
 */ 
public interface OverFlowSurface {
	/** 
	 * <p>
	 * 查询CLS_LOAN : 溢缴款列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsOverFlowLoanList(FetchRequest request) throws Exception;
	/**
	 * 溢缴款弹出框数据
	 * @param billNo
	 */
	Tuple getLoanAndCust(String billNo) throws Exception;
	/**
	 * 溢缴款弹出框数据
	 * @param billNo
	 */
	String getCradPackage(String billNo) throws Exception;
	/**
	 * 溢出款转出保存
	 * @param billNo
	 */
	void saveOverFlowButtonPage(String cardNo, String contrNo, String billNo, String amount) throws Exception;
	/**
	 * 溢出款转出历史记录
	 * @param billNo
	 */
	FetchResponse<?> queryClsOverFlowHisList(String billNo,FetchRequest request) throws Exception;

}
