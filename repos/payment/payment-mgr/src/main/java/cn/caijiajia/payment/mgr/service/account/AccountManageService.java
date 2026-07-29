package cn.caijiajia.payment.mgr.service.account;


import cn.caijiajia.payment.client.wrapper.account.ApplyOpenAccountResponse;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceInfoReq;
import cn.caijiajia.payment.common.req.account.SyncAccountBalanceInfoResp;
import cn.caijiajia.payment.common.req.paymgr.account.AccountVerifyReq;
import cn.caijiajia.payment.common.req.paymgr.account.ApplyOpenAccountReq;
import cn.caijiajia.payment.common.req.paymgr.account.EnabledAccountReq;
import cn.caijiajia.payment.common.req.paymgr.account.FileUploadReq;
import cn.caijiajia.payment.common.req.paymgr.account.ModifyAccountReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountBalanceListReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountInitReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountListReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountLogListReq;
import cn.caijiajia.payment.common.req.paymgr.account.QueryAccountTransListReq;
import cn.caijiajia.payment.common.req.paymgr.account.SaveAccountDetailReq;
import cn.caijiajia.payment.common.req.paymgr.account.SubmitOpenAccountReq;
import cn.caijiajia.payment.common.resp.account.ApplyOpenAccountResp;
import cn.caijiajia.payment.common.resp.account.QueryAccountInitResp;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountBalanceListResp;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountFullInfoResp;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountTransVo;
import cn.caijiajia.payment.common.resp.paymgr.account.QueryAccountListResp;
import cn.caijiajia.payment.common.resp.paymgr.account.QueryAccountLogListResp;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.trade.common.bpm.bo.BpmNoticeInfo;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 账户管理服务
 *
 * @author: wuqingwu
 * @create: 2025/04/29 15:47
 */
public interface AccountManageService {
    /**
     * 申请开户
     * @param req 请求对象
     */
    ApplyOpenAccountResp applyOpenAccount(ApplyOpenAccountReq req);

    /**
     * 开户资料上传
     * @param req
     * @return url
     */
    String fileUpload(FileUploadReq req);

    /**
     * 提交开户
     * @param req 请求对象
     */
    void submitOpenAccount(SubmitOpenAccountReq req);

    /**
     * 金额验证
     * @param req 请求对象
     */
    void accountVerify(AccountVerifyReq req);

    /**
     * 查询账户列表
     * @param req 请求对象
     * @return 账户列表
     */
    QueryAccountListResp queryAccountList(QueryAccountListReq req);

    /**
     * 管理页查询初始化信息
     * @param req 请求对象
     * @return 初始化信息
     */
    QueryAccountInitResp queryAccountInitInfo(QueryAccountInitReq req);

    /**
     * 发起二次开户
     * @param accountDo 账户对象
     */
    void secondOpenAccount(AccountDo accountDo);

    /**
     * 二次开户成功后更新资料
     * @param accountDo 账户
     */
    void refreshSecondAccountInfo(AccountDo accountDo);

    /**
     * 保存账户资料
     * @param req 请求
     */
    void saveAccountDetail(SaveAccountDetailReq req);

    /**
     * 查询账户详情
     * @param accountId 账户编号
     * @return 账户详情
     */
    AccountFullInfoResp queryAccountFullInfo(String accountId);

    /**
     * 查询账户余额列表
     * @param req 请求对象
     * @return 响应对象
     */
    AccountBalanceListResp queryAccountBalanceList(QueryAccountBalanceListReq req);

    /**
     * 查询账户余额
     * @param accountId 账户id
     * @param operator  操作人
     * @return 可用金额
     */
    Long queryAccountBalance(String accountId,String operator);

    /**
     * 同步清分账户余额
     *
     * @param syncAccountBalanceInfoReq 请求对象
     * @return 响应对象
     */
    SyncAccountBalanceInfoResp syncClAccountBalanceInfo(SyncAccountBalanceInfoReq syncAccountBalanceInfoReq);

    /**
     * 开户工单审批完成处理
     * @param bpmNoticeInfo 审批结果
     */
    void dealOpenAccountResult(BpmNoticeInfo bpmNoticeInfo);

    /**
     * 启用账户、停用账户
     * @param enabledAccountReq 请求对象
     * @return 工单号
     */
    String enabledAccount(EnabledAccountReq enabledAccountReq);

    /**
     * 启用账户、停用账户审批完成处理
     * @param bpmNoticeInfo 审批结果
     */
    void dealEnableAccountResult(BpmNoticeInfo bpmNoticeInfo);

    /**
     * 更新开户结果
     * @param accountDo 账户
     * @param applyOpenAccountResponse 开户结果
     * @param accountStatusPayGw 支付网关账户状态
     */
    void updateOpenAccountResult(AccountDo accountDo, ApplyOpenAccountResponse applyOpenAccountResponse, AccountStatus accountStatusPayGw);

    /**
     * 查询账户日志列表
     * @param req 请求对象
     * @return 响应对象
     */
    QueryAccountLogListResp queryAccountLogList(QueryAccountLogListReq req);

    /**
     * 查询账户交易列表
     * @param req 请求对象
     * @return 响应对象
     */
    List<AccountTransVo> queryAccountTransList(QueryAccountTransListReq req);

    /**
     * 导出账户交易列表
     * @param req 请求对象
     * @param response 响应对象
     * @throws IOException 异常
     */
    void exportAccountTransExcel(QueryAccountTransListReq req, HttpServletResponse response) throws IOException;

    /**
     * 修改账户
     * @param modifyAccountReq 请求对象
     * @return 响应对象
     */
    String modifyAccount(ModifyAccountReq modifyAccountReq);

    /**
     * 修改账户审批完成处理
     * @param bpmNoticeInfo 审批结果
     */
    void dealEditAccountResult(BpmNoticeInfo bpmNoticeInfo);
}
