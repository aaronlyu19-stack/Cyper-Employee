package cn.caijiajia.fundcore.service.standard.infoupload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferRecordBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.FileTransferType;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.FileTransferRecordService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.CommonConstant.*;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.*;

/**
 * @author zengxiaojie
 * 协议入口类
 */
@Slf4j
@Service
public class FundStandardContractEntranceProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private Configs configs;

    public static final String UPLOAD_FILE_BY_STREAM = "uploadFileByStream";

    @Autowired
    private FileTransferRecordService fileTransferRecordService;

    @Autowired
    private ContractTransitService contractTransitService;

    /**
     * 主要完成协议interfaceId的获取，即要生成哪些协议
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 判断当前是什么阶段，授信前、授信后、放款前、放款后
        Map<String, Object> facts = processContext.getFacts();

        // 资料上传完成后，下一个节点走向（结束还是还有其他流程，授信前、放款前还有后续流程；授信后、放款后流程结束）
        String fileConfigKey = MapUtils.getString(facts, BizFlowFactsConstants.ACTION_PHASE_KEY) + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE +
                MapUtils.getString(facts, BizFlowFactsConstants.TIME_PHASE_KEY) + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE
                + BizFlowFactsConstants.UPLOAD_INFO;

        // 是否发送资方上传完成通知
//        processContext.addFact("needSendFundUploadResult", YesNoEnum.NO.name());
        String bank = lendTransBo.getLendForm().getBank();
        boolean isUploadFileByStream = configs.getBankAssetidList().containsKey(UPLOAD_FILE_BY_STREAM) && configs.getBankAssetidList().get(UPLOAD_FILE_BY_STREAM).contains(bank);
        if (isUploadFileByStream) {
            processContext.addFact("needSendFundUploadResult", YesNoEnum.YES.name());
        }

        //浙商异步文件上传后需要通知资方,非所有协议都通知
        if (BankEnum.ZSBANK.name().equals(lendTransBo.getBank()) &&  lendTransBo.getLendProcess().getLendResult() != null && lendTransBo.getLendProcess().getLendResult().getLoanNo() != null &&  BizSupportEnum.LEND.equals(lendTransBo.getBizSupport()) ) {
            processContext.addFact("needSendFundUploadResult", YesNoEnum.YES.name());
        }

        // 如果当前阶段需要要上传资料
        if (MapUtils.getObject(facts, fileConfigKey) != null) {
            // 获取需要上传的资料信息
            log.info("资料上传参数,facts={},fileConfigKey={},uploadInfo={}", facts, fileConfigKey, MapUtils.getObject(facts, fileConfigKey));
            Object uploadInfo = MapUtils.getObject(facts, fileConfigKey);
            List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigs = JSONArray.parseArray(JSON.toJSONString(uploadInfo), SparklingStrategyOutBo.FileGenerateConfig.class);
            List<FileTransferRecordBo> fileTransferRecordBos = new ArrayList<>();

            // 传输类型 sftp http
            String transType = fileGenerateConfigs.get(0).getTransferType();

            if (fileGenerateConfigs.stream().anyMatch(a -> UPLOAD_INFO_CONTRACT_KEY.equals(a.getFileType()) && FileTransferType.HTTP2.getTransferType().equals(a.getTransferType()))) {
                // 协议 http传输
                processContext.addFact(DecisionInputConstant.CONTRACT_TRANSFER_TYPE, FileTransferType.HTTP2.getTransferType());
            }
            processContext.addFact(DecisionInputConstant.UPLOAD_TRANSFER_TYPE, transType);


            // URL生成方式
            processContext.addFact(DecisionInputConstant.APPLY_FILE_GENERATE_URL, "url".equals(transType) ? YesNoEnum.YES.name() : YesNoEnum.NO.name());
            // 如果需要上传影像，添加上传输入项
            boolean isHaveIdImage = fileGenerateConfigs.stream().filter(fileGenerateConfig -> UPLOAD_INFO_IMAGE_KEY.equals(fileGenerateConfig.getFileType())).count() > 0;
            processContext.addFact(DecisionInputConstant.ID_IMAGE_NEED_FOR_UPLOAD, isHaveIdImage ? YesNoEnum.YES.name() : YesNoEnum.NO.name());
            //只补传协议，无需补传影像件
            if (lendTransBo.isFixEsignFlag() && !lendTransBo.isUploadImage()) {
                isHaveIdImage = false;
                processContext.addFact(DecisionInputConstant.ID_IMAGE_NEED_FOR_UPLOAD, YesNoEnum.NO.name());
            }
            if (isHaveIdImage) {
                // 影像件，可能是身份证正反面 或 活体
                List<FileTransferRecordBo> imageRecordBo = buildIdImageRecordBo(fileGenerateConfigs, lendTransBo);
                if (CollectionUtils.isNotEmpty(imageRecordBo)) {
                    fileTransferRecordBos.addAll(imageRecordBo);
                }
            }

            // 是否需要生成协议
            boolean isHaveContract = fileGenerateConfigs.stream().filter(fileGenerateConfig -> UPLOAD_INFO_CONTRACT_KEY.equals(fileGenerateConfig.getFileType())).count() > 0;
            processContext.addFact(DecisionInputConstant.CONTRACT_INFO_NEED_FOR_UPLOAD, isHaveContract ? YesNoEnum.YES.name() : YesNoEnum.NO.name());
            //补传协议，无需重复生成协议
            if (lendTransBo.isFixEsignFlag() && lendTransBo.isNotGenerateContract()) {
                processContext.addFact(DecisionInputConstant.CONTRACT_INFO_NEED_FOR_UPLOAD, YesNoEnum.NO.name());
            }
            if (isHaveContract) {
                // 协议
                List<FileTransferRecordBo> contractRecordBo = buildContractRecordBo(fileGenerateConfigs, lendTransBo);
                if (CollectionUtils.isNotEmpty(contractRecordBo)) {
                    fileTransferRecordBos.addAll(contractRecordBo);
                }
            }

            // 是否需要传输营业执照
            boolean isHaveLicenseImage = fileGenerateConfigs.stream().filter(fileGenerateConfig -> UPLOAD_INFO_LICENSE_IMAGE_KEY.equals(fileGenerateConfig.getFileType())).count() > 0;
            processContext.addFact(DecisionInputConstant.LICENSE_IMAGE_NEED_FOR_UPLOAD, isHaveLicenseImage ? YesNoEnum.YES.name() : YesNoEnum.NO.name());
            if (isHaveLicenseImage && contractTransitService.noNeedUploadLicenseImage(lendTransBo.getBank(), lendTransBo.getAssetId())) {
                isHaveLicenseImage = false;
                processContext.addFact(DecisionInputConstant.LICENSE_IMAGE_NEED_FOR_UPLOAD, YesNoEnum.NO.name());
            }
            if (isHaveLicenseImage) {
                //营业执照
                List<FileTransferRecordBo> licenseImageRecordBo = buildLicenseImageRecordBo(fileGenerateConfigs, lendTransBo);
                if (CollectionUtils.isNotEmpty(licenseImageRecordBo)) {
                    fileTransferRecordBos.addAll(licenseImageRecordBo);
                }
            }

            // 是否需要发送客户信息
            boolean isSendCustomerInfo = fileGenerateConfigs.stream().filter(fileGenerateConfig -> UPLOAD_INFO_CUSTOMER_INFO_KEY.equals(fileGenerateConfig.getFileType())).count() > 0;
            processContext.addFact(DecisionInputConstant.CUSTOM_INFO_NEED_FOR_UPLOAD, isSendCustomerInfo ? YesNoEnum.YES.name() : YesNoEnum.NO.name());

            // 将需要传输的文件初始化落表
            if (CollectionUtils.isNotEmpty(fileTransferRecordBos)) {
                fileTransferRecordService.batchSaveFileTransferRecord(fileTransferRecordBos);
            }
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    private FileTransferRecordBo buildFileTransfer(String fileType, String transferType, LendTransBo lendTransBo, String contractName) {
        return FileTransferRecordBo.builder()
                .uid(lendTransBo.getUid())
                .bizSerial(lendTransBo.getBizSerial())
                .stageOrderNo(lendTransBo.getStageOrderNo())
                .fileType(fileType)
                .status(StatusEnum.INIT.name())
                .transferType(transferType)
                .contractName(contractName)
                .build();
    }

    private List<FileTransferRecordBo> buildIdImageRecordBo(List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigs, LendTransBo lendTransBo) {
        List<String> fileNames = Lists.newArrayList(DATA_JSON_ID_CARD_FRONT_KEY, DATA_JSON_ID_CARD_BACK_KEY, DATA_JSON_LIVE_PHOTOT1_KEY,
                DATA_JSON_LIVE_PHOTOT2_KEY, DATA_JSON_LIVE_PHOTOT3_KEY, DATA_JSON_LIVE_PHOTOT4_KEY);
        SparklingStrategyOutBo.FileGenerateConfig idImageFileConfig = fileGenerateConfigs.stream().filter(fileGenerateConfig -> fileGenerateConfig.getFileType().equals("idImage"))
                .findFirst()
                .orElse(null);

        List<SparklingStrategyOutBo.FileNameConfig> fileNameConfigs = Optional.ofNullable(idImageFileConfig).map(fileGenerateConfig -> fileGenerateConfig.getFileNameConfigs()).orElse(null);
        if (!CollectionUtils.isNotEmpty(fileNameConfigs)) {
            return null;
        }

        String transferType = idImageFileConfig.getTransferType();

        List<FileTransferRecordBo> list = new ArrayList<>();
        fileNameConfigs.stream().forEach(fileNameConfig -> {
            String s = fileNames.stream().filter(str -> str.equals(fileNameConfig.getFileNameKey())).findFirst().orElse(null);
            if (CommonConstant.DATA_JSON_LIVE_PHOTOT1_KEY.equals(s)) {
                list.add(buildFileTransfer(TRANSFER_FILE_TYPE_LIVE_PHOTO, transferType, lendTransBo, null));
            } else if (!CommonConstant.DATA_JSON_LIVE_PHOTOT1_KEY.equals(s) && s.contains("livePhoto")) {//取非第一张活体截图
                list.add(buildFileTransfer(TRANSFER_FILE_TYPE_LIVE_PHOTO, transferType, lendTransBo, null));
            } else if (CommonConstant.DATA_JSON_ID_CARD_FRONT_KEY.equals(s)) {
                list.add(buildFileTransfer(TRANSFER_FILE_TYPE_ID_CARD_FRONT, transferType, lendTransBo, null));
            } else if (CommonConstant.DATA_JSON_ID_CARD_BACK_KEY.equals(s)) {
                list.add(buildFileTransfer(TRANSFER_FILE_TYPE_ID_CARD_BACK, transferType, lendTransBo, null));
            }
        });

        return list;
    }

    private List<FileTransferRecordBo> buildContractRecordBo(List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigs, LendTransBo lendTransBo) {
        SparklingStrategyOutBo.FileGenerateConfig contractFileConfig = fileGenerateConfigs.stream().filter(fileGenerateConfig -> fileGenerateConfig.getFileType().equals(UPLOAD_INFO_CONTRACT_KEY))
                .findFirst()
                .orElse(null);

        List<SparklingStrategyOutBo.FileNameConfig> contractfileNameConfigs = Optional.ofNullable(contractFileConfig)
                .map(fileGenerateConfig -> fileGenerateConfig.getFileNameConfigs()).orElse(null);
        if (!CollectionUtils.isNotEmpty(contractfileNameConfigs)) {
            return null;
        }

        String transferType = contractFileConfig.getTransferType();

        return contractfileNameConfigs.stream().map(fileNameConfig -> buildFileTransfer(TRANSFER_FILE_TYPE_CONTRACT, transferType, lendTransBo, fileNameConfig.getFileNameKey())).collect(Collectors.toList());

    }

    private List<FileTransferRecordBo> buildLicenseImageRecordBo(List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigs, LendTransBo lendTransBo) {
        SparklingStrategyOutBo.FileGenerateConfig fileConfig = fileGenerateConfigs.stream().filter(fileGenerateConfig -> fileGenerateConfig.getFileType().equals(UPLOAD_INFO_LICENSE_IMAGE_KEY))
                .findFirst()
                .orElse(null);

        List<SparklingStrategyOutBo.FileNameConfig> fileNameConfigs = Optional.ofNullable(fileConfig)
                .map(fileGenerateConfig -> fileGenerateConfig.getFileNameConfigs()).orElse(null);
        if (!CollectionUtils.isNotEmpty(fileNameConfigs)) {
            return null;
        }

        String transferType = fileConfig.getTransferType();

        List<FileTransferRecordBo> list = new ArrayList<>();
        fileNameConfigs.stream().forEach(fileNameConfig -> {
            list.add(buildFileTransfer(TRANSFER_FILE_TYPE_LICENSE_IMAGE, transferType, lendTransBo, fileNameConfig.getFileNameKey()));
        });

        return list;
    }

}
