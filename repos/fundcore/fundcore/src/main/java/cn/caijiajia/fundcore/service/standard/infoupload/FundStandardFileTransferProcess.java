package cn.caijiajia.fundcore.service.standard.infoupload;

import cn.caijiajia.bankgateway.common.bo.FileTransferMsgBo;
import cn.caijiajia.bankgateway.common.constant.FundTransferFileType;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.FileTransferRecordBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.FileTransferRecordService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.infoupload.build.FundStandardFileGwTransferReqBuilder;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.constant.CommonConstant.*;
import static java.util.stream.Collectors.toList;

/**
 * sftp传输方式处理
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardFileTransferProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundStandardFileGwTransferReqBuilder fileGwTransferReqBuilder;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Autowired
    private FileTransferRecordService fileTransferRecordService;

    @Autowired
    private ContractTransitService contractTransitService;

    @Autowired
    protected RedisSerivce redisSerivce;

    private static final String CONTRACT_TRANSFER = "fundcore:contract:migrate:%s:%s:%s:%s";

    @Autowired
    private BankDockingProducer bankDockingProducer;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_UPLOAD, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            List<FileGwTransferReq> fileGwTransferReq = fileGwTransferReqBuilder.buildFileTransferReq(lendTransBo, processContext.getFacts());
            if (CollectionUtils.isEmpty(fileGwTransferReq)) {
                log.info("资方在当前节点没有需要上传的文件,bank={},bizSupport={}", lendTransBo.getBank(), lendTransBo.getBizSupport());
                //若当前流程有生成，但当前节点没有需要上传的文件，则不调资方文件通知
                processContext.addFact("needSendFundUploadResult", YesNoEnum.NO.name());
                return createSuccessProcessResult();
            }

            for (FileGwTransferReq req : fileGwTransferReq) {

                // 发生文件传输状态
                sendFileTransferMsg(lendTransBo, req, processContext.getFacts(), StatusEnum.INIT.name());

                FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(req);
                if (fileGwTransferResp != null
                        && fileGwTransferResp.isAccept()
                        && "2000".equals(fileGwTransferResp.getCode())) {
                    lendTransBo.getLendProcess().setDstPath(fileGwTransferResp.getDstPath());
                    List<String> fileNames = req.getSubFileTransferReqs().stream()
                            .map(SubFileTransferReq::getDstFileName)
                            .collect(toList());
                    lendTransBo.setContractNames(fileNames);
                } else {
                    return createPausedProcessResult(fileGwTransferResp != null ? fileGwTransferResp.getDesc() : "请求异常网关返回未空");
                }
                // 发送文件传输状态
                sendFileTransferMsg(lendTransBo, req, processContext.getFacts(), StatusEnum.SUCCESS.name());


                // 传输的文件状态修改
                fileTransferRecordService.updateFileTransferRecord(FileTransferRecordBo.builder()
                        .bizSerial(lendTransBo.getBizSerial())
                        .stageOrderNo(lendTransBo.getStageOrderNo())
                        .fileTypes(Lists.newArrayList(TRANSFER_FILE_TYPE_ID_CARD_FRONT, TRANSFER_FILE_TYPE_ID_CARD_BACK, TRANSFER_FILE_TYPE_LIVE_PHOTO, TRANSFER_FILE_TYPE_CONTRACT))
                        .status(StatusEnum.SUCCESS.name())
                        .transferTime(new Date())
                        .build());
            }

            if (contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank())
                    && !lendTransBo.isFixEsignFlag() && !contractTransitService.bizFlowGrayContract(lendTransBo.getBank())) {
                //授信前、放款前需要上传文件，判断文件是否上传完成
                if (processContext.getFacts().get(BizFlowFactsConstants.TIME_PHASE_KEY).equals(BizFlowFactsConstants.BEFORE)
                        && processContext.getFacts().get(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG).equals(YesNoEnum.YES.name())) {
                    String contractMigrateSerial = String.format(CONTRACT_TRANSFER, processContext.getFacts().get(BizFlowFactsConstants.ACTION_PHASE_KEY),
                            processContext.getFacts().get(BizFlowFactsConstants.TIME_PHASE_KEY), lendTransBo.getStageOrderNo(), lendTransBo.getBank());
                    redisSerivce.set(contractMigrateSerial, YesNoEnum.YES.name(), 10, TimeUnit.DAYS);
                }
            }
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("文件传输异常", e);
            return createPausedProcessResult("文件传输异常");
        }
    }

    private void sendFileTransferMsg(LendTransBo lendTransBo, FileGwTransferReq req, Map<String, Object> facts, String status) {
        try {
            List<FileTransferMsgBo.FileTransferBo> fileTransferBos = buildTransferFile(req.getSubFileTransferReqs(), status, "sftp");
            FileTransferMsgBo fileTransferMsgBo = FileTransferMsgBo.builder()
                    .fileTransferBos(fileTransferBos)
                    .uid(lendTransBo.getUid())
                    .bizSerial(fundConfigService.ifLightAsset(lendTransBo.getBank(), lendTransBo.getAssetId()) ? (Strings.isNullOrEmpty(lendTransBo.getCreditApplyNo()) ? lendTransBo.getStageOrderNo() : lendTransBo.getCreditApplyNo()) : lendTransBo.getStageOrderNo())
                    .fund(lendTransBo.getBank())
                    .transferTime(new Date())
                    .transferPeriod(String.join("_", Optional.ofNullable(facts).map(map -> facts.get(BizFlowFactsConstants.ACTION_PHASE_KEY)).map(String::valueOf).orElse(""),
                            Optional.ofNullable(facts).map(map -> facts.get(BizFlowFactsConstants.TIME_PHASE_KEY)).map(String::valueOf).orElse("")))
                    .build();

            bankDockingProducer.sendFileTransferMsg(fileTransferMsgBo);
        } catch (Exception e) {
            log.warn("fund file transfer error", e);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    private List<FileTransferMsgBo.FileTransferBo> buildTransferFile(List<SubFileTransferReq> fileTransferReqs, String status, String transferType) {
        return fileTransferReqs.stream().map(file -> {
            FileTransferMsgBo.FileTransferBo fileTransferBo = FileTransferMsgBo.FileTransferBo.builder()
                    .status(status)
                    .shuheFilePath(file.getSrcFileId())
                    .fundFilePath(file.getDstFileName())
                    .fileType(convertFileType(file.getSrcFileExt()))
                    .contractCode(file.getSrcFileExt())
                    .transferType(transferType)
                    .build();
            return fileTransferBo;
        }).collect(toList());
    }

    private String convertFileType(String fileTag) {
        String fileType;

        switch (fileTag) {
            case "idCardFont":
                fileType = FundTransferFileType.ID_CARD_FRONT;
                break;
            case "idCardBack":
                fileType = FundTransferFileType.ID_CARD_BACK;
                break;
            case "livePhoto1":
                fileType = FundTransferFileType.LIVE_PHOTO;
                break;
            default:
                fileType = null;
                break;
        }

        if (fileType == null) {
            if (fileTag.contains("license")) {
                fileType = FundTransferFileType.LICENSE;
            } else {
                fileType = FundTransferFileType.CONTRACT;
            }
        }
        return fileType;
    }

}
