package cn.sunline.cls.own.surface.api.loanManage;


import java.util.Map;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjApplyReq;
import cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjApplyResp;
import cn.sunline.cls.own.surface.api.loanManage.protocol.TxnAdjRegParam;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.dbs.PageInfo;



/**
 * 调账申请
 * @author longx
 *
 */
public interface ITxnAdjApplySurface {
	
	/**
	 * 获取贷款信息
	 * @param req
	 * @param pageInfo
	 * @return
	 */
	PageInfo<TxnAdjApplyResp> queryClsLoanList(TxnAdjApplyReq req, PageInfo<TxnAdjApplyResp> pageInfo);
	
	/**
	 * 提交申请信息
	 * @param reg
	 * @return
	 */
	 void saveTxnAdjReg(TxnAdjRegParam param) throws ProcessException;
	
	/**
	 * 获取申请基本信息（申请详细页面）
	 * @param billNo
	 * @return
	 */
	ClsLoan getLoan(String billNo) ;
	/**
	 * 获取调账期数Select数据
	 * @param billNo
	 * @return
	 */
	Map<String, String> getTermSelectMapData(String billNo);
	/**
	 * 获取借据的自定义费项
	 * @param billNo
	 * @return
	 */
	Map<String, String> getCodeSelectMapData(String billNo);
	/**
	 * 检查借据是否存在在途订单
	 * @param billNo
	 * @return
	 */
	boolean checkHasJourneyOrder(String billNo);



}
