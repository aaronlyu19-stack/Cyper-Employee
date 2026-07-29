package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.esign.transfer.ESignTransferCompositeService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 传输文件
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 14:28
 * @Version 1.0
 **/
@Slf4j
@Service
public class EsignTransferProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private ESignTransferCompositeService eSignTransferCompositeService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            String bank = lendTransBo.getBank();
            FileTransferNode transferNode = eSignTransferCompositeService.transfer(lendTransBo);
            if (transferNode == null) {
                throw new CjjClientException(ErrorResponse.CONTRACT_UPLOAD_ERR_CODE, "合同未完成，等待重试");
            }
            FileTransferBo bo = FileTransferBo.builder().bank(bank).first(transferNode).build();
            String bizSerial = UuidUtils.getUuid();
            String bsKey = configs.getContractUploadBsKey().get(bank);
            bizFlowFactory.runBizFlow(bank, bsKey, bizSerial, Maps.newHashMap(), bo);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn(String.format("资方%s的Esign合同传输异常", DbKeyThreadlocalStore.getBankThreadLocal()), e);
            return createPausedProcessResult("Esign合同传输异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
