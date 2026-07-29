package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.client.wrapper.account.UploadAccountRequest;
import cn.caijiajia.payment.client.wrapper.account.UploadAccountResponse;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.AccountFileType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.context.OpenAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import cn.caijiajia.payment.domain.dto.account.AccountFileDo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.mgr.service.payconfig.BizCodeService;
import cn.caijiajia.payment.repository.manager.master.IAccountDetailRepository;
import cn.caijiajia.payment.util.BizSerialUtil;
import cn.caijiajia.payment.util.PayExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件上传渠道
 *
 * @author: wuqingwu
 * @create: 2025/05/13 14:07
 */
@Service(BizFlowMgrConstants.OPEN_ACCOUNT_PROCESS_PA000030)
public class OpenAccountPA000030Service extends BaseOpenAccountProcess {


    @Autowired
    private BizCodeService bizCodeService;
    @Autowired
    private IAccountDetailRepository accountDetailRepository;


    @Override
    protected ProcessResult process(ProcessContext<OpenAccountContext> processContext, OpenAccountContext openAccountContext) {

        List<AccountFileDo> accountFileDos = accountFileRepository.queryByAccountIdAndType(openAccountContext.getAccountId(), Arrays.asList(AccountFileType.values()));
        AccountDetailDo accountDetailDo = accountDetailRepository.getByAccountId(openAccountContext.getAccountId());
        ThirdPartyChannel thirdPartyChannel = openAccountContext.getThirdPartyChannel();
        //组织调用苏商文件上传参数
        BizCodeConfig bizCodeConfig = bizCodeService.getSmbBizCodeConfig(PayChannelEnum.valueOf(thirdPartyChannel.getChannelCode().name()));
        openAccountContext.setMerchantId(bizCodeConfig.getMerchantId());
        UploadAccountRequest uploadAccountRequest = new UploadAccountRequest();
        uploadAccountRequest.setThirdPartyChannel(thirdPartyChannel);
        uploadAccountRequest.setAccountFileDos(accountFileDos);
        uploadAccountRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(openAccountContext.getMerchantId()));
        uploadAccountRequest.setMerchantId(openAccountContext.getMerchantId());
        uploadAccountRequest.setAccountDetailDo(accountDetailDo);
        //调用苏商开户，异常不处理，等待查询
        UploadAccountResponse uploadAccountResponse = accountManagePayGwClient.uploadFile(uploadAccountRequest);
        //更新数据库，文件信息
        if(TransResultStatus.FAILED.equals(uploadAccountResponse.getTransResultStatusEnum())){
            return createErrorProcessResult("文件上传异常:"+uploadAccountResponse.getThirdPartyMessage());
        }
        if(TransResultStatus.SUCCESS.equals(uploadAccountResponse.getTransResultStatusEnum())){
            if(CollectionUtils.isEmpty(uploadAccountResponse.getAccountFileDos())){
                throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.ACCOUNT_FILE_UPLOAD_ERROR);
            }
            List<AccountFileDo> updAccountFileDos = uploadAccountResponse.getAccountFileDos().stream().map(item ->
                AccountFileDo.builder()
                        .fileNo(item.getFileNo())
                        .outPath(item.getOutPath())
                        .build()
            ).collect(Collectors.toList());
            accountFileRepository.updFilesByFileNo(updAccountFileDos);
            return createSuccessProcessResult();
        }
        return createErrorProcessResult("文件上传响应异常" + uploadAccountResponse.getThirdPartyMessage());
    }


    @Override
    public String getName() {
        return "文件上传到渠道";
    }
}
