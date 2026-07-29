package cn.sunline.cls.own.surface.api.audit;

import org.springframework.ui.Model;

import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;
import cn.sunline.cls.own.surface.api.audit.protocol.ReconciliationAuditParm;
import cn.sunline.cls.own.surface.api.audit.protocol.item.ReconciliationAuditResp;
import cn.sunline.dbs.PageInfo;

/**
 * 调账审核页面接口
 * 
 * @author yunht
 *
 */
public interface IReconciliationAuditSurface {

	/**
	 * 获取调账审核列表数据
	 * 
	 * @param auditParm
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ReconciliationAuditResp> queryReconciliationAudit(ReconciliationAuditParm auditParm, PageInfo<ReconciliationAuditResp> pageInfo) throws Exception;

	/**
	 * 获取审核页面表格数据
	 * 
	 * @param id
	 * @return
	 */
	PageInfo<ClsTerm> queryClsTermList(String billNo, PageInfo<ClsTerm> pageInfo);

	/**
	 * 根据借据号查询调账数据,申请人数据,审核数据
	 * 
	 * @param billNo
	 * @return
	 */
	Model queryRecDetail(Model model, String txnAdjId);

	/**
	 * 修改审核信息
	 * 
	 * @param billNo
	 * @return
	 */
	void save(ClsTxnAdjReg clsTxnAdjReg);


}
