package cn.caijiajia.payment.mgr.controller;

import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.RespCodeEnum;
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
import cn.caijiajia.payment.mgr.bo.account.AccountTransInfoParseRuleConfigFileBo;
import cn.caijiajia.payment.mgr.service.account.IAccountTransInfoMgrService;
import cn.caijiajia.payment.mgr.util.ResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.util.List;


/**
 * 账户交易明细相关操作运营类操作MGR类
 */
@Slf4j
@RestController
@Api(value = "账户交易明细MGR类 Api")
public class AccountTransInfoController {

    @Autowired
    private IAccountTransInfoMgrService accountTransInfoMgrService;

    /**
     * 文件大小最大限制
     */
    private static final Long FILE_SIZE_MAX_LIMIT_CONST = 10 * 1024 * 1024L;

    /**
     * 下载非CBS银行流水标准解析规则配置文件
     *
     * @param fileNo   文件编号
     * @param response 请求响应
     */
    @GetMapping(value = "/account/trans-info/parse-rule/template/download/{fileNo}")
    @ApiOperation("下载非CBS银行流水标准解析规则配置文件")
    public void downloadParseRuleTemplate(@PathVariable String fileNo, final HttpServletResponse response) {
        try {

            //向客户端输出文件
            final String fileName = URLEncoder.encode("账户交易流水导入规则.xlsx", GlobalConstants.UTF_8);
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\""); // 注意大小写和空格，前端是严格正则匹配的
            response.setContentType("application/octet-stream");

            IOUtils.copy(this.getClass().getClassLoader().getResourceAsStream("template/账户交易流水导入规则.xlsx"), response.getOutputStream());
        } catch (Exception e) {
            log.info("downloadParseRuleTemplate error", e);
            throw new CjjClientException(ErrorResponseConstants.UPLOAD_FAILED_EMPTY_FILE_CODE, ErrorResponseConstants.UPLOAD_FAILED_EMPTY_FILE_MSG);
        }
    }

    /**
     * 上传文件
     *
     * @param file 文件
     * @return 上传结果
     */
    @PostMapping(value = "/account/trans-info/file/upload")
    @ApiOperation("上传文件")
    public ResponseData<AccountTransUploadFileResp> upLoadFile(@RequestPart("file") MultipartFile file) {
        Args.notNull(file, "文件不能为空");
        String fileName = file.getOriginalFilename();
        Args.notBlank(fileName, "文件名不能为空");
        String extStr = fileName.substring(fileName.lastIndexOf("."));
        Args.check(AccountTransInfoParseRuleConfigFileBo.SUPPORT_FILE_SUFFIX.contains(extStr), "文件类型错误，非excel文件");

        // 校验文件大小
        if (file.getSize() >= FILE_SIZE_MAX_LIMIT_CONST) {
            // 文件大小超过最大值限制
            return ResponseUtil.fail(RespCodeEnum.ERR_FILE_SIZE_MAX_LIMIT);
        }

        return accountTransInfoMgrService.uploadAccountTransFile(file);
    }

    /**
     * 上传非CBS银行流水标准化转换解析规则配置文件
     *
     * @param accountTransParseRuleFileUploadReq 导入规则文件解析请求
     * @return 导入规则文件解析结果
     */
    @PostMapping(value = "/account/trans-info/parse-rule/upload")
    @ApiOperation("非CBS银行流水标准化转换解析规则配置文件")
    public ResponseData<AccountTransParseRuleFileUploadResp> uploadTransInfoParseRule(@Valid @RequestBody AccountTransParseRuleFileUploadReq accountTransParseRuleFileUploadReq) {
        String userName = ParameterThreadLocal.getName();
        accountTransParseRuleFileUploadReq.setCreatedBy(userName);
        accountTransParseRuleFileUploadReq.setUpdatedBy(userName);

        return accountTransInfoMgrService.saveTransInfoParseRuleByFile(accountTransParseRuleFileUploadReq);
    }

    /**
     * 编辑非CBS银行流水标准化转换规则
     *
     * @param updateAccountTransParseRuleReq
     * @return 更新异常信息响应
     */
    @PostMapping(value = "/account/trans-info/parse-rule/batch-update")
    @ApiOperation("非CBS银行流水标准化转换解析规则编辑")
    public ResponseData<UpdateAccountTransParseRuleResp> updateTransInfoParseRule(@Valid @RequestBody UpdateAccountTransParseRuleReq updateAccountTransParseRuleReq) {
        String userName = ParameterThreadLocal.getName();
        updateAccountTransParseRuleReq.setUpdatedBy(userName);

        return accountTransInfoMgrService.updateTransInfoParseRule(updateAccountTransParseRuleReq);
    }

    /**
     * 查询非CBS银行流水标准化转换规则
     *
     * @param queryAccountTransParseRuleReq 查询解析规则请求
     * @return 解析规则查询结果
     */
    @PostMapping(value = "/account/trans-info/parse-rule/query")
    @ApiOperation("查询非CBS银行流水标准化转换解析规则配置文件")
    public ResponseData<QueryAccountTransParseRuleResp> queryAccountTransParseRule(@Valid @RequestBody QueryAccountTransParseRuleReq queryAccountTransParseRuleReq) {
        return accountTransInfoMgrService.queryAccountTransParseRule(queryAccountTransParseRuleReq);
    }

    /**
     * 查询支持银行流水标准化转换银行信息
     *
     * @param queryAccountTransParseRuleBankInfoReq 查询支持解析规则银行信息请求
     * @return 银行信息
     */
    @PostMapping(value = "/account/trans-info/parse-rule/bank-info/query")
    @ApiOperation("查询支持银行流水标准化转换银行信息")
    public ResponseData<QueryAccountTransParseRuleBankInfoResp> queryAccountTransParseBankInfoRule(@Valid @RequestBody QueryAccountTransParseRuleBankInfoReq queryAccountTransParseRuleBankInfoReq) {
        return accountTransInfoMgrService.queryAccountTransParseBankInfoRule(queryAccountTransParseRuleBankInfoReq);
    }

    /**
     * 查询支持银行流水标准化转换规则操作日志
     *
     * @param queryAccountTransParseRuleOperationLogReq 查询银行流标准化转换规则操作日志请求
     * @return 操作日志明细
     */
    @PostMapping(value = "/account/trans-info/parse-rule/log/query")
    @ApiOperation("查询支持银行流水标准化转换规则操作日志")
    public ResponseData<QueryAccountTransParseRuleOperationLogResp> queryAccountTransParseRuleOperationLog(@Valid @RequestBody QueryAccountTransParseRuleOperationLogReq queryAccountTransParseRuleOperationLogReq) {
        return accountTransInfoMgrService.queryAccountTransParseRuleOperationLog(queryAccountTransParseRuleOperationLogReq);
    }

    /**
     * 上传银行流水文件
     *
     * @param accountTransFileUploadReq 上传银行流水相关文件请求
     * @return 银行流水上传结果
     */
    @PostMapping(value = "/account/trans-info/upload")
    @ApiOperation("银行流水文件上传")
    public ResponseData<AccountTransFileUploadResp> uploadTransInfo(@Valid @RequestBody AccountTransFileUploadReq accountTransFileUploadReq) {
        return accountTransInfoMgrService.saveTransInfoByFile(accountTransFileUploadReq);
    }

    /**
     * 查询银行账号信息
     *
     * @param queryAccountBankCardInfoReq 查询银行账号信息
     * @return 银行账号信息
     */
    @PostMapping(value = "/account/trans-info/parse-rule/bank-card-no-info/query")
    @ApiOperation("查询银行账号信息")
    public ResponseData<List<QueryAccountBankCardInfoResp>> queryAccountBankCardInfo(@Valid @RequestBody QueryAccountBankCardInfoReq queryAccountBankCardInfoReq) {
        return accountTransInfoMgrService.queryAccountBankCardInfo(queryAccountBankCardInfoReq);
    }

    /**
     * 查询银行流水信息
     *
     * @param queryAccountTransInfoReq 查询银行流水信息请求
     * @return 银行流水明细信息
     */
    @PostMapping(value = "/account/trans-info/query")
    @ApiOperation("银行流水信息查询")
    public ResponseData<QueryAccountTransInfoResp> queryTransInfo(@Valid @RequestBody QueryAccountTransInfoReq queryAccountTransInfoReq) {
        return accountTransInfoMgrService.queryTransInfo(queryAccountTransInfoReq);
    }

    /**
     * 删除银行流水信息，物理删除
     *
     * @param deleteAccountTransInfoReq 清理账务流水请求
     * @return 删除结果
     */
    @PostMapping(value = "/account/trans-info/delete")
    @ApiOperation("银行流水删除")
    public ResponseData<DeleteAccountTransResp> deleteTransInfo(@Valid @RequestBody DeleteAccountTransInfoReq deleteAccountTransInfoReq) {
        return accountTransInfoMgrService.deleteTransInfo(deleteAccountTransInfoReq);
    }
}
