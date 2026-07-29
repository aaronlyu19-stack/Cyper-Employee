package cn.caijiajia.payment.mgr.controller;

import cn.caijiajia.payment.common.enums.AccountFileType;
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
import cn.caijiajia.payment.common.resp.base.ResponseData;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountBalanceListResp;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountFullInfoResp;
import cn.caijiajia.payment.common.resp.paymgr.account.AccountTransVo;
import cn.caijiajia.payment.common.resp.paymgr.account.QueryAccountListResp;
import cn.caijiajia.payment.common.resp.paymgr.account.QueryAccountLogListResp;
import cn.caijiajia.payment.mgr.service.account.AccountManageService;
import cn.caijiajia.payment.mgr.util.ResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * 账户管理
 *
 * @author: wuqingwu
 * @create: 2025/04/29 11:01
 */
@Slf4j
@RestController
@RequestMapping("/account")
@Api(value = "账户管理MGR类 Api")
public class AccountManageController {

    @Autowired
    private AccountManageService accountManageService;

    @PostMapping("/queryAccountInitInfo")
    @ApiOperation("管理页查询初始化信息")
    public ResponseData<QueryAccountInitResp> queryAccountInitInfo(@Valid @RequestBody QueryAccountInitReq req){
        return ResponseUtil.success(accountManageService.queryAccountInitInfo(req));
    }

    @PostMapping("/applyOpenAccount")
    @ApiOperation("申请开户")
    public ResponseData<ApplyOpenAccountResp> applyOpenAccount(@Valid @RequestBody ApplyOpenAccountReq req){
        return ResponseUtil.success(accountManageService.applyOpenAccount(req));
    }

    @PostMapping("/fileUpload")
    @ApiOperation("开户资料上传")
    public ResponseData<String> fileUpload(@RequestPart("file") MultipartFile file,
                                           @RequestParam("accountId") String accountId,
                                           @RequestParam("fileType") AccountFileType fileType,
                                           @RequestParam("createBy") String createBy){
        String ossUrl = accountManageService.fileUpload(FileUploadReq.builder().accountId(accountId).file(file).createBy(createBy).fileType(fileType).build());
        return ResponseUtil.success(ossUrl);
    }

    @PostMapping("/saveAccountDetail")
    @ApiOperation("保存账户资料")
    public ResponseData saveAccountDetail(@Valid @RequestBody SaveAccountDetailReq req){
        accountManageService.saveAccountDetail(req);
        return ResponseUtil.success();
    }

    @PostMapping("/submitOpenAccount")
    @ApiOperation("提交开户")
    public ResponseData submitOpenAccount(@Valid @RequestBody SubmitOpenAccountReq req){
        accountManageService.submitOpenAccount(req);
        return ResponseUtil.success();
    }


    @PostMapping("/accountVerify")
    @ApiOperation("金额验证")
    public ResponseData accountVerify(@Valid @RequestBody AccountVerifyReq req){
        accountManageService.accountVerify(req);
        return ResponseUtil.success();
    }

    @PostMapping("/queryAccountList")
    @ApiOperation("查询账户列表")
    public ResponseData<QueryAccountListResp> queryAccountList(@Valid @RequestBody QueryAccountListReq req){
        return ResponseUtil.success(accountManageService.queryAccountList(req));
    }

    @GetMapping("/queryAccountFullInfo")
    @ApiOperation("查询账户详情")
    public ResponseData<AccountFullInfoResp> queryAccountFullInfo(@Valid @RequestParam(value = "accountId") String accountId){
        return ResponseUtil.success(accountManageService.queryAccountFullInfo(accountId));
    }


    /**
     * 查询账户余额列表
     * @param req 请求对象
     * @return 响应对象
     */
    @PostMapping("/queryAccountBalanceList")
    @ApiOperation("查询账户余额列表")
    public ResponseData<AccountBalanceListResp> queryAccountBalanceList(@Valid @RequestBody QueryAccountBalanceListReq req){
        return ResponseUtil.success(accountManageService.queryAccountBalanceList(req));
    }

    /**
     * 查询账户余额
     * @param accountId 账户id
     * @param operator 操作人
     * @return 响应对象
     */
    @GetMapping("/queryAccountBalance")
    @ApiOperation("查询账户渠道余额")
    public ResponseData<Long> queryAccountBalance(@RequestParam("accountId") String accountId,@RequestParam("operator") String operator){
        return ResponseUtil.success(accountManageService.queryAccountBalance(accountId,operator));
    }

    /**
     * 同步清分账户余额
     * 1.从清分渠道查询账户余额
     * 2.更新账户余额
     * 3.返回账户余额信息
     *
     * @param syncAccountBalanceInfoReq 请求对象
     * @return 账户余额信息
     */
    @PostMapping("/syncClAccountBalanceInfo")
    @ApiOperation("同步清分账户余额")
    public ResponseData<SyncAccountBalanceInfoResp> syncClAccountBalanceInfo(@Valid @RequestBody SyncAccountBalanceInfoReq syncAccountBalanceInfoReq) {
        return ResponseUtil.success(accountManageService.syncClAccountBalanceInfo(syncAccountBalanceInfoReq));
    }

    /**
     * 启用账户、停用账户
     * @param enabledAccountReq 账户
     * @return 响应对象
     */
    @PostMapping("/enabledAccount")
    @ApiOperation("启用账户、停用账户")
    public ResponseData<String> enabledAccount(@Valid @RequestBody EnabledAccountReq enabledAccountReq){
        return ResponseUtil.success(accountManageService.enabledAccount(enabledAccountReq));
    }

    /**
     * 查询账户日志列表
     * @param req 请求对象
     * @return 响应对象
     */
    @PostMapping("/queryAccountLogList")
    @ApiOperation("查询账户日志列表")
    public ResponseData<QueryAccountLogListResp> queryAccountLogList(@Valid @RequestBody QueryAccountLogListReq req){
        return ResponseUtil.success(accountManageService.queryAccountLogList(req));
    }


    /**
     * 查询账户交易列表
     * @param req 请求对象
     * @return 响应对象
     */
    @PostMapping("/queryAccountTransList")
    @ApiOperation("查询账户交易列表,实时查询渠道")
    public ResponseData<List<AccountTransVo>> queryAccountTransList(@Valid @RequestBody QueryAccountTransListReq req){
        return ResponseUtil.success(accountManageService.queryAccountTransList(req));
    }

    /**
     * 导出账户交易列表
     * @param req 请求对象
     * @param response 响应对象
     * @throws IOException 异常
     */
    @PostMapping("/exportAccountTransExcel")
    @ApiOperation("导出账户交易列表")
    public void exportAccountTransExcel(@RequestBody QueryAccountTransListReq req,HttpServletResponse response) throws IOException {
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=account_trans.xlsx");
        // 调用服务层导出数据
        accountManageService.exportAccountTransExcel(req, response);
    }


    /**
     * 修改账户
     * @param modifyAccountReq 账户
     * @return 响应对象
     */
    @PostMapping("/modifyAccount")
    @ApiOperation("修改账户")
    public ResponseData<String> modifyAccount(@Valid @RequestBody ModifyAccountReq modifyAccountReq){
        return ResponseUtil.success(accountManageService.modifyAccount(modifyAccountReq));
    }

}
