package cn.sunline.cls.base.surface.api.loanInq;

import java.util.List;

import cn.sunline.cls.base.surface.api.loanInq.protocol.ClsCurrentCupplyResp;
import cn.sunline.cls.base.surface.api.loanInq.protocol.ClsLoanDetailResp;
import cn.sunline.cls.base.surface.api.loanInq.protocol.ClsTermRepayPlanResp;
import cn.sunline.cls.infrastructure.model.bo.BClsLoan;
import cn.sunline.cls.infrastructure.model.bo.BClsLoanAcct;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * CLS_LOAN : 借据信息表 Surface 接口
 * </p>
 * @version 1.0 2019-06-19 修改内容:初版
 */ 
public interface LoanInqSurface {

	/** 
	 * <p>
	 * 查询CLS_LOAN : 借据信息表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryLoanInqList(FetchRequest request) throws Exception;
	
	/** 
	 * <p>
	 * 查询所有CLS_LOAN : 借据信息表
	 * </p>
	 * @return
	 * @throws Exception
	 */
	List<BClsLoan> findAllLoanInq() throws Exception;

	/** 
	 * <p>
	 * 查询CLS_LOAN : 借据信息表详情
	 * </p>
	 * @return
	 * @throws Exception
	 */
	BClsLoan findLoanInqByBillNo(String billNo) throws Exception;

	/**
	 * 根据合同号查询合同信息
	 * @param contrNo
	 * @return
	 */
	BClsLoanAcct getContractByContrNo(String contrNo);

//	/**
//	 * 通过客户编号查询客户工作信息
//	 * @param
//	 * @return
//	 */
//	FetchResponse<?> queryClsCustWorkListByCustId(FetchRequest request) throws Exception;
//
//	/**
//	 * 通过客户编号查询客户联系人信息
//	 * @param request
//	 * @return
//	 */
//	FetchResponse<?> queryClsCustContactListByCustId(FetchRequest request) throws Exception;

//	/**
//	 * 通过客户编号查询客户银行卡信息列表
//	 * @param request
//	 * @return
//	 * @throws Exception
//	 */
//	FetchResponse<?> queryClsCustCardListByCustId(FetchRequest request)throws Exception;
//
//	/**
//	 * 通过客户编号查询客户地址信息列表
//	 * @param request
//	 * @return
//	 */
//	FetchResponse<?> queryClsCustAddressListByCustId(FetchRequest request)throws Exception ;
	/**
	 * 通过合同号查询合同信息
	 * @param contrNo
	 * @return
	 */
	BClsLoanAcct queryClsContractByContrNo(String contrNo);
	/**
	 * 通过合同号查询借据信息
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsLoanInqList(FetchRequest request) throws Exception;

	/**
	 * 查通过借据编号查询贷款详情下的财务信息
	 * @param billNo
	 * @return
	 * @throws Exception
	 */
	ClsLoanDetailResp getClsLoanByBillNo(String billNo) throws Exception;

	/**
	 * @param request
	 * @return
	 */
	FetchResponse<?> getClsLoanAgeHstByBillNo(FetchRequest request) throws Exception;

	/**
	 * 通过借据编号加载期供信息数据(还款计划展示)
	 * @param billNo
	 * @return
	 */
	ClsTermRepayPlanResp queryClsTermListByBillNo(String billNo) throws Exception;

	/**
	 * 查询期供历史列表数据(历史还款计划)
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsLoanRegListByBillNo(FetchRequest request) throws Exception;

	/**
	 * 通过贷款请求编号查询还款计划历史记录1
	 * @param loanRegId
	 * @param billNo
	 * @return
	 * @throws Exception
	 */
	ClsTermRepayPlanResp queryClsTermHstListByLoanRegId(String loanRegId, String billNo) throws Exception;

	/**
	 * 通过贷款请求编号查询还款计划历史记录2
	 * @param loanRegId
	 * @param billNo
	 * @return
	 * @throws Exception
	 */
	ClsTermRepayPlanResp queryClsTermListByLoanRegId(String loanRegId, String billNo) throws Exception;
	
	/**
	 * 通过借据编号查询期供信息列表
	 * @param billNo
	 * @return
	 */
	List<ClsCurrentCupplyResp> queryClsTermAndTermFeeByBillNo(String billNo);

	/**
	 * 查询交易流水列表数据
	 * @param request
	 * @return
	 */
	FetchResponse<?> queryClsTxnListByBillNo(FetchRequest request) throws Exception;

	/**
	 * 查询交易总账列表数据
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsTxnGlListByTxnSeq(FetchRequest request) throws Exception;

	/**
	 * 通过借据编号查询订单信息
	 * @param request
	 * @return
	 */
	FetchResponse<?> queryClsOrderListByBillNo(FetchRequest request) throws Exception;

	/**
	 * 查询贷款事件list
	 * @param request
	 * @return
	 */
	FetchResponse<?> queryClsLoanEventList(FetchRequest request) throws Exception;

}
