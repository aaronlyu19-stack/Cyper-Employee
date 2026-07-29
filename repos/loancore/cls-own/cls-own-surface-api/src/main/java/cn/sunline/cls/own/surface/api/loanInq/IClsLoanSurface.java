package cn.sunline.cls.own.surface.api.loanInq;


import java.util.List;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanAgeHst;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanEvent;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ClsLoanInqReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ClsOrderReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ClsTxnReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsCurrentCupplyResp;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsLoanDetailResp;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsLoanInqResp;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsLoanQueryContractResp;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsTermRepayPlanResp;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsTxnGlDetailResp;
import cn.sunline.dbs.PageInfo;


/**
 * 服务接口
 * @author 侯华兵  
 *
 */
public interface IClsLoanSurface {
	

	/**
	 * 通过借据编码获取借据数据
	 * @param billNo
	 * @return ClsLoan
	 */
	ClsLoanDetailResp getClsLoanByBillNo(String billNo);
	/**
	 * 通过借据编码获取账龄历史数据
	 * @param id
	 * @return ClsLoan
	 */

	PageInfo<ClsLoanAgeHst> getClsLoanAgeHstByBillNo(String billNo, PageInfo<ClsLoanAgeHst> pageInfo);
	/**
	 * 加载数据
	 * @return PageInfo
	 */
	PageInfo<ClsLoanInqResp> queryClsLoanInqList(ClsLoanInqReq queryParam, PageInfo<ClsLoanInqResp> pageInfo);

	/**
	 * 通过借据编号加载期供信息数据(还款计划展示)
	 * @param billNo
	 * @return
	 */
	ClsTermRepayPlanResp queryClsTermListByBillNo(String billNo);

	/**
	 * 通过贷款请求编号查询还款计划历史记录1
	 * @param loanRegId
	 * @return
	 */
	ClsTermRepayPlanResp queryClsTermHstListByLoanRegId(String loanRegId,String billNo);
	/**
	 * 通过借据编号查询贷款信息注册
	 * @param billNo
	 * @return
	 */
	List<ClsLoanReg> queryClsLoanRegListByBillNo(String billNo);
	/**
	 * 通过借据编号查询订单信息表
	 * @param billNo
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ClsOrder> queryClsOrderListByBillNo(ClsOrderReq clsOrderReq, PageInfo<ClsOrder> pageInfo);
	/**
	 * 通过订单id查询交易总账流水表
	 * @param txnSeq
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ClsTxnGlDetailResp> queryClsTxnGlListByTxnSeq(String txnSeq, PageInfo<ClsTxnGlDetailResp> pageInfo);
	/**
	 * 通过借据编号查询交易流水
	 * @param clsTxnReq
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ClsTxn> queryClsTxnListByBillNo(ClsTxnReq clsTxnReq, PageInfo<ClsTxn> pageInfo);
	
	/**
	 * 通过合同编号查询合同信息
	 * @param contrNo
	 * @return
	 */
	ClsLoanQueryContractResp queryClsContractByContrNo(String contrNo);
	/**
	 * 查询贷款事件列表，查询参数优先级contrNo > billNo > custId
	 * @param billNo
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ClsLoanEvent> queryClsLoanEventList(String billNo, String contrNo, String custId, PageInfo<ClsLoanEvent> pageInfo);
	/**
	 * 通过借据编号查询当前期供信息
	 * @param billNo
	 * @return
	 */
	List<ClsCurrentCupplyResp> queryClsTermAndTermFeeByBillNo(String billNo);
	/**
	 * 通过借据编号查询期供历史信息（历史还款计划）
	 * @param billNo
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ClsLoanReg> queryClsLoanRegListByBillNo(String billNo, PageInfo<ClsLoanReg> pageInfo);
	/**
	 * 通过贷款请求编号查询还款计划历史记录2
	 * @param loanRegId
	 * @return
	 */
	ClsTermRepayPlanResp queryClsTermListByLoanRegId(String loanRegId,String billNo);

}
