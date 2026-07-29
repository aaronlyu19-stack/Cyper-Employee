package cn.sunline.cls.base.surface.loanInq;

import java.util.List;

import cn.sunline.cls.infrastructure.model.bo.BClsLoanReg;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * CLS_LOAN_REG : 借据登记表 Surface 接口
 * </p>
 * @version 1.0 2019-07-05 修改内容:初版
 */ 
public interface ClsLoanRegSurface {

	/** 
	 * <p>
	 * 查询CLS_LOAN_REG : 借据登记表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsLoanRegList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 用信审核任务查询
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsLoanRegCreditList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 用信审核任务查询
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsLoanRegCreditHisList(FetchRequest request) throws Exception;
	
	/** 
	 * <p>
	 * 查询所有CLS_LOAN_REG : 借据登记表
	 * </p>
	 * @return
	 * @throws Exception
	 */
	List<BClsLoanReg> findAllClsLoanReg() throws Exception;

	/** 
	 * <p>
	 * 查询CLS_LOAN_REG : 借据登记表详情
	 * </p>
	 * @return
	 * @throws Exception
	 */
	BClsLoanReg findClsLoanRegByLoanRegId(String loanRegId) throws Exception;

	/** 
	 * <p>
	 * 查看审核时的数据
	 * </p>
	 * @return
	 * @throws Exception
	 */
//	LetterAuditResp queryCheckPaymentButtonPage(String billNo, String loanRegId) throws Exception;
	/** 
	 * <p>
	 * 保存审核数据
	 * </p>
	 * @return
	 * @throws Exception
	 */
	void savePaymentButtonPage(String loanRegId, String auditResult, String auditMemo) throws Exception;
	/** 
	 * <p>
	 * 审核时的用信历史
	 * </p>
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryAuditHistoryByContrNo(String contrNo, FetchRequest request) throws Exception;

}
