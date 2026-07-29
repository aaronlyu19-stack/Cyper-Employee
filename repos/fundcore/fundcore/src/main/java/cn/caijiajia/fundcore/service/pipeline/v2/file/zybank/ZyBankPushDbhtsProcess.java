package cn.caijiajia.fundcore.service.pipeline.v2.file.zybank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.contract.upload.impl.ZyBankFileUploadService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.FileTransferNodeUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
public class ZyBankPushDbhtsProcess extends AutoNameProcess<FileTransferBo> {
    private static final int NUM_PER_PAGE = 30;
    @Autowired
    private ZyBankFileUploadService zyBankFileUploadService;
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;
    @Autowired
    private TransLogService transLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo esignRechargeBo) {
        // 当前页码
        int curPage = esignRechargeBo.getCurPage() == 0 ? 1 : esignRechargeBo.getCurPage();
        try {
            String bank = esignRechargeBo.getBank();
            Date execDate = esignRechargeBo.getExecDate();
            createTransLog(bank,context.getBizSerial(),execDate);
            Tuple<Boolean, List<String>> orderNoTuple = fileGenAndTransferFactory.getSupportService(FileGenTypeEnum.CONTRACTUPLOAD)
                    .getGenInfos(bank, execDate, curPage, NUM_PER_PAGE);
            List<String> orderNos = orderNoTuple.getRight();
            // 根据分页来判断是否继续
            if (!CollectionUtils.isEmpty(orderNos)) {
                List<FileTransferNode> nodes = orderNos.stream()
                        .map(orderNo -> {
                            // 针对参数做兼容
                            LendForm lendForm = LendForm.builder().stageOrderNo(orderNo).build();
                            LendTransBo lendTransBo = LendTransBo.builder().bank(DbKeyThreadlocalStore.getBankThreadLocal())
                                    .lendForm(lendForm).build();
                            FileTransferNode transferNode = zyBankFileUploadService.transfer(lendTransBo);
                            return transferNode;
                        })
                        .filter(transferNode -> transferNode != null)
                        .collect(toList());

                if (CollectionUtils.isEmpty(nodes)) {
                    log.info("中原银行dbht文件传输,未查到相应担保合同！");
                    return createSuccessProcessResult();
                }

                FileTransferNode headNode = FileTransferNodeUtils.joinNodes(nodes);
                FileTransferBo bo = FileTransferBo.builder().bank(bank).first(headNode).build();
                String bizSerial = "BATCH" + UUID.randomUUID().toString();
                String bsKey = configs.getContractUploadBsKey().get(bank);
                bizFlowFactory.runBizFlow(bank, bsKey, bizSerial, Maps.newHashMap(), bo);
            }else{
                log.info("中原银行dbht文件传输,未查到相应订单！");
            }

            // true则为最后查询页
            if (orderNoTuple.getLeft()) {
                updateTransLogSuccess(context.getBizSerial());
                context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.NO);
            } else {
                // 当前页处理完成，查询下一页
                esignRechargeBo.setCurPage(curPage + 1);
                context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.YES);
            }
            return createSuccessProcessResult();

        } catch (Exception e) {
            log.warn("中原银行dbht文件传输失败", e);
            return createPausedProcessResult("中原银行dbht文件传输失败");
        }
    }

    private void createTransLog(String bank, String bizSerial,Date execDate) {
        TransLog transLog = transLogService.selectTransLogByBizSerial(bizSerial);
        if (transLog == null) {
            TransLog settleLog = new TransLog();
            settleLog.setTransSerial(bizSerial);
            settleLog.setBizSerial(bizSerial);
            settleLog.setTransType("UPLOAD_DBHT");
            settleLog.setSubTransType("UPLOAD_DBHT");
            settleLog.setResult(TransResultStatus.UNKNOWN.name());
            settleLog.setBank(bank);
            settleLog.setMerchDate(execDate);
            log.info("中原银行transLog:{}", JSONObject.toJSONString(settleLog));
            transLogService.insertSelective(settleLog);
        }
    }

    private void updateTransLogSuccess(String bizSerial) {
        TransLog updateLog = new TransLog();
        updateLog.setResult(TransResultStatus.SUCCESS.name());
        transLogService.updateTransLogByBizSerial(updateLog, bizSerial);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
