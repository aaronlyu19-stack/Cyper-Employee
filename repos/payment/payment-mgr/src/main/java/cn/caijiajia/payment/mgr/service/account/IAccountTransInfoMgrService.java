package cn.caijiajia.payment.mgr.service.account;

import cn.caijiajia.payment.common.req.paymgr.account.AccountTransFileUploadReq;
import cn.caijiajia.payment.common.req.paymgr.account.AccountTransParseRuleFileUploadReq;
import cn.caijiajia.payment.common.req.paymgr.account.DeleteAccountTransInfoReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountBankCardInfoReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountTransInfoReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountTransParseRuleBankInfoReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountTransParseRuleOperationLogReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountTransParseRuleReq;
import cn.caijiajia.payment.common.req.paymgr.account.UpdateAccountTransParseRuleReq;
import cn.caijiajia.payment.common.resp.base.ResponseData;
import cn.caijiajia.payment.common.resp.paymgr.account.*;
import cn.caijiajia.trade.common.bpm.bo.BpmTransBo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 账户交易明细MGR服务类
 */
public interface IAccountTransInfoMgrService {

    /**
     * 上传文件
     *
     * @param file
     * @return
     */
    ResponseData<AccountTransUploadFileResp> uploadAccountTransFile(MultipartFile file);

    /**
     * 保存交易明细文件解析规则-文件方式
     *
     * @param accountTransParseRuleFileUploadReq 交易明细解析规则文件
     * @return
     */
    ResponseData<AccountTransParseRuleFileUploadResp> saveTransInfoParseRuleByFile(AccountTransParseRuleFileUploadReq accountTransParseRuleFileUploadReq);

    /**
     * 编辑交易明细文件解析规则
     *
     * @param updateAccountTransParseRuleReq 交易明细解析规则文件
     * @return
     */
    ResponseData<UpdateAccountTransParseRuleResp> updateTransInfoParseRule(UpdateAccountTransParseRuleReq updateAccountTransParseRuleReq);

    /**
     * 查询交易明细文件解析规则
     *
     * @param queryAccountTransParseRuleReq
     * @return
     */
    ResponseData<QueryAccountTransParseRuleResp> queryAccountTransParseRule(QueryAccountTransParseRuleReq queryAccountTransParseRuleReq);

    /**
     * 查询支持银行流水标准化转换银行信息
     *
     * @param queryAccountTransParseRuleBankInfoReq
     * @return
     */
    ResponseData<QueryAccountTransParseRuleBankInfoResp> queryAccountTransParseBankInfoRule(QueryAccountTransParseRuleBankInfoReq queryAccountTransParseRuleBankInfoReq);


    /**
     * 查询导入规则对应的银行信息
     *
     * @param queryAccountBankCardInfoReq
     * @return
     */
    ResponseData<List<QueryAccountBankCardInfoResp>> queryAccountBankCardInfo(QueryAccountBankCardInfoReq queryAccountBankCardInfoReq);

    /**
     * 保存交易明细-文件方式
     *
     * @param accountTransFileUploadReq 交易明细解析规则文件
     * @return
     */
    ResponseData<AccountTransFileUploadResp> saveTransInfoByFile(AccountTransFileUploadReq accountTransFileUploadReq);

    /**
     * 查询交易流水信息
     *
     * @param queryAccountTransInfoReq
     * @return
     */
    ResponseData<QueryAccountTransInfoResp> queryTransInfo(QueryAccountTransInfoReq queryAccountTransInfoReq);

    /**
     * 删除导入规则
     *
     * @param deleteAccountTransInfoReq
     * @return
     */
    ResponseData<DeleteAccountTransResp> deleteTransInfo(DeleteAccountTransInfoReq deleteAccountTransInfoReq);

    /**
     * 查询审批日志
     *
     * @param queryAccountTransParseRuleOperationLogReq
     * @return
     */
    ResponseData<QueryAccountTransParseRuleOperationLogResp> queryAccountTransParseRuleOperationLog(QueryAccountTransParseRuleOperationLogReq queryAccountTransParseRuleOperationLogReq);

    /**
     * bpm审批通过
     * @param bpmTransBo
     */
    void bpmNoticeInfoProcessing(BpmTransBo bpmTransBo, String startUid);

    /**
     * 审批拒绝
     * @param bpmTransBo
     */
    void bpmNoticeInfoRejected(BpmTransBo bpmTransBo, String startUid);

}
