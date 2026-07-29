package cn.sunline.cls.base.surface.loanInq;

import java.util.Map;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;


/** 
 * <p>用信审核接口</p>
 * @version 1.0 2017年2月16日 Zcoup 修改内容:初版
 */ 
public interface ILetterAuditSurface {
	
    /** 
     * <p>分页查询用信</p>
     * <p>date：2017年2月16日下午6:40:21</p>
     * @author Zcoup
     * @param clsLoanReg
     * @param pageInfo
     * @return
     */
//    PageInfo<LetterAuditResp> queryLetterAuditPaging(LetterAuditReq letterAuditQueryParam, PageInfo<LetterAuditResp> pageInfo);
    FetchResponse<?> queryLetterAuditPaging(FetchRequest request, Class<?> clazz) throws Exception;
    /** 
     * <p>根据借据号查询 审核页面 的单条申请信息</p>
     * <p>date：2017年2月18日下午1:31:27</p>
     * @author Zcoup
     * @param billNo
     * @return
     */
//    LetterAuditResp queryApplyInfoByLoanRegId(String loanRegId);
    
    /** 
     * <p>保存审核结果和备注</p>
     * <p>date：2017年2月20日上午10:49:54</p>
     * @author Zcoup
     * @param billNo
     * @param loanRegStatus
     * @param applyMemo
     */
    void editAudit(String loanRegId, String auditResult, String auditMemo);
    
    /** 
     * <p>根据合同号查询用信审核历史记录</p>
     * <p>date：2017年2月20日下午1:56:28</p>
     * @author Zcoup
     * @param contrNo
     * @param pageInfo
     * @return
     */
//    PageInfo<ClsLoanReg> queryAuditHistoryByContrNo(String contrNo, PageInfo<ClsLoanReg> pageInfo);
    FetchResponse<?> queryAuditHistoryByContrNo(FetchRequest request, Class<?> clazz) throws Exception;
    /** 
     * <p>返回产品及子产品code、name的map对象</p>
     * <p>date：2017年4月22日下午5:57:24</p>
     * @author
     * @return
     */
    Map<String, String> getProductAndProductSubCodeNameMap();
}
