package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.client.feign.filegw.IAccountFileGwClient;
import cn.caijiajia.payment.client.wrapper.account.AccountFileRequest;
import cn.caijiajia.payment.client.wrapper.account.AccountFileResp;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.AccountFileType;
import cn.caijiajia.payment.domain.bo.common.context.OpenAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountFileDo;
import cn.caijiajia.payment.util.PayExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 开户上传文件sftp
 *
 * @author: wuqingwu
 * @create: 2025/05/13 14:07
 */
@Service(BizFlowMgrConstants.OPEN_ACCOUNT_PROCESS_PA000020)
public class OpenAccountPA000020Service extends BaseOpenAccountProcess {

    @Autowired
    private IAccountFileGwClient accountFileGwClient;

    @Override
    protected ProcessResult process(ProcessContext<OpenAccountContext> processContext, OpenAccountContext openAccountContext) {

        List<AccountFileDo> accountFileDos = accountFileRepository.queryByAccountIdAndType(openAccountContext.getAccountId(), Arrays.asList(AccountFileType.values()));
        //校验文件
        checkFile(accountFileDos);

        OpenAccountContext requestParam = processContext.getRequestParam();
        //上传至ftp，并更新数据库
        for (AccountFileDo accountFileDo : accountFileDos) {
            //如不为空，则表明已上传
            if (StringUtils.isBlank(accountFileDo.getFtpPath())) {
                AccountFileRequest accountFileRequest = buildAccountFileRequest(accountFileDo, requestParam);

                AccountFileResp accountFileResp = accountFileGwClient.uploadFile(accountFileRequest);

                String status = accountFileResp.getStatus();
                if (!AccountFileResp.RESULT_STATUS_SUCCESS.equals(status)) {
                    // 文件上传到sftp
                    return createErrorProcessResult("文件上传失败");
                }

                accountFileRepository.updFileByFileNo(AccountFileDo.builder().fileNo(accountFileDo.getFileNo()).ftpPath(accountFileResp.getDstPath()).build());
            }
        }
        return createSuccessProcessResult();
    }

    /**
     * 构建文件网关请求参数
     *
     * @param accountFileDo 账户文件信息
     * @return 文件网关请求参数
     */
    private AccountFileRequest buildAccountFileRequest(AccountFileDo accountFileDo, OpenAccountContext requestParam) {
        // 文件网关请求业务参数
        AccountFileRequest.ExtFormField extFormField = AccountFileRequest.ExtFormField.builder()
                .fileName(accountFileDo.getFileName())
                .build();
        AccountFileRequest accountFileRequest = AccountFileRequest.builder()
                .extFormField(extFormField)
                .build();
        accountFileRequest.setThirdPartyChannel(requestParam.getThirdPartyChannel());
        return accountFileRequest;
    }

    private void checkFile(List<AccountFileDo> accountFileDos) {
        if (CollectionUtils.isEmpty(accountFileDos)) {
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_FILE_UNEXIST_ERROR, String.format(ErrorRspCodeEnum.ACCOUNT_FILE_UNEXIST_ERROR.getMsg(), ""));
        }
        if (accountFileDos.stream().noneMatch(item -> AccountFileType.BUSINESS_LICENSE.equals(item.getFileType()))) {
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_FILE_UNEXIST_ERROR, String.format(ErrorRspCodeEnum.ACCOUNT_FILE_UNEXIST_ERROR.getMsg(), AccountFileType.BUSINESS_LICENSE.getDesc()));
        }
        if (accountFileDos.stream().noneMatch(item -> AccountFileType.ID_CARD_BACK.equals(item.getFileType()))) {
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_FILE_UNEXIST_ERROR, String.format(ErrorRspCodeEnum.ACCOUNT_FILE_UNEXIST_ERROR.getMsg(), AccountFileType.ID_CARD_BACK.getDesc()));
        }
        if (accountFileDos.stream().noneMatch(item -> AccountFileType.ID_CARD_FRONT.equals(item.getFileType()))) {
            throw PayExceptionUtils.newServerExceptionWihtMsg(ErrorRspCodeEnum.ACCOUNT_FILE_UNEXIST_ERROR, String.format(ErrorRspCodeEnum.ACCOUNT_FILE_UNEXIST_ERROR.getMsg(), AccountFileType.ID_CARD_FRONT.getDesc()));
        }
    }


    @Override
    public String getName() {
        return "开户文件上传sftp";
    }


}
