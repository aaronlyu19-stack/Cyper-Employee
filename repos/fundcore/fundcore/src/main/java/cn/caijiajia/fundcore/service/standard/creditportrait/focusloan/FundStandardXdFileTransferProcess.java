package cn.caijiajia.fundcore.service.standard.creditportrait.focusloan;

import cn.caijiajia.bankgateway.common.constant.focusloan.CreditScene;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.resp.ContractSnapshotResponse;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.idcardchange.IdCardChangeResult;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.fundcore.service.contract.ContractSystemService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.infoupload.build.IdImageLivePhotoSubTransferReqBuilder;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;
import static java.util.stream.Collectors.toList;

/**
 * 两个场景
 * 1.小贷贷前获取ac生成的征信协议，获取身份证影像、活体上传SFTP
 * <p>
 * 2.小贷放款成功/失败后，上传征信协议
 *
 * @author 黄士民
 * @date 2024/8/30 17:40
 */
@Slf4j
@Service
public class FundStandardXdFileTransferProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Autowired
    private Configs configs;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    @Autowired
    private CreditPortraitService creditPortraitService;

    @Autowired
    private IdImageLivePhotoSubTransferReqBuilder idImageLivePhotoSubTransferReqBuilder;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ContractSystemService contractService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private TransLogService transLogService;

    private static final String AUTH_DATE = "authDate";
    private static final String SIGN_DATE = "signDate";
    private static final String TEMPLATE_CODE = "templateCode";
    private static final String CREDIT_SCREEN = "creditScene";
    private static final String RH = "RH";
    private static final String CREDIT = "CREDIT";
    /**
     * 后续删除
     * @param processContext
     * @param lendTransBo
     */
    public void fixXdFile(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        doProcessAction(processContext, lendTransBo);
    }


    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        Map<String, Object> facts = processContext.getFacts();
        List<SubFileTransferReq> subFileTransferReq;
        List<SubFileTransferReq> contractFileReq = new ArrayList<>();
        List<SubFileTransferReq> imageFileReq;
        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(lendTransBo.getBank());
        // 新同步流程 只走指定场景文件上传
        if (facts.containsKey(DecisionInputConstant.FACT_IS_NEW_FLOW) &&
                YesNoEnum.YES.name().equals(facts.get(DecisionInputConstant.FACT_IS_NEW_FLOW))) {
            String creditType = lendTransBo.getDataJson().getString("creditType");
            contractFileReq = buildFileTransferReq(lendTransBo, creditType);
        } else {
            contractFileReq = buildContractFileTransferReq(lendTransBo, bankInfoConfig);
        }
        imageFileReq = buildImageFileTransferReq(lendTransBo, processContext, bankInfoConfig);
        Tuple<Boolean, List<SubFileTransferReq>> subFileTransferTuple = checkAndReturnContractFileReq(contractFileReq,
                imageFileReq, lendTransBo, bankInfoConfig);
        if (BooleanUtils.isFalse(subFileTransferTuple.getLeft())
                && !BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(lendTransBo.getBizSupport())) {
            return createPausedProcessResult("上传资料为空");
        }

        // 影像变更，但是获取不到影像，直接认为成功
        if (BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(lendTransBo.getBizSupport()) && CollectionUtils.isEmpty(subFileTransferTuple.getRight())) {
            // 不需要授信前上传资料
            processContext.addFact(CREDIT_BEFORE_UPLOAD_INFO_FLAG, YesNoEnum.NO.name());
            // 影像变更上传资料失败
            IdCardChangeResult changeResult = IdCardChangeResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg("影像为空")
                    .build();
            lendTransBo.setIdCardChangeResult(changeResult);
            processContext.addFact(FACT_CHECK_FILE_UPLOAD_STATUS, StatusEnum.FAIL.name());
            TransLog transLogByBizSerial = transLogService.findTransLogByBizSerial(lendTransBo.getBizSerial(), BizSupportEnum.ID_CARD_CHANGE_NOTIFY.name());
            if (transLogByBizSerial != null && transLogByBizSerial.getCreatedAt().before(DateTime.now().minusDays(1).toDate())) {
                // 按照失败处理记录
                TransLog updateLog = new TransLog();
                updateLog.setBizSerial(lendTransBo.getBizSerial());
                updateLog.setResult(TransResultStatus.FAILED.name());
                updateLog.setMessage("影像为空");
                transLogService.updateTransLogByBizSerial(updateLog, lendTransBo.getBizSerial());
                return createErrorProcessResult("影像为空，按照失败处理");
            }
            return createSuccessProcessResult();
        }

        subFileTransferReq = subFileTransferTuple.getRight();
        // 上传文件
        FileGwTransferResp fileGwTransferResp = doFileGwTransfer(lendTransBo, subFileTransferReq);
        if (BooleanUtils.isFalse(fileGwTransferResp.isAccept())) {
            LogMonitorUtil.monitor(LogMonitorEnum.FOCUS_LOAN_XD_FILE_UPLOAD_FAIL, lendTransBo.getUid());
            return createPausedProcessResult("文件上传失败！");
        }
        // 返回上传成功的目的父目录
        lendTransBo.getLendProcess().setDstPath(fileGwTransferResp.getDstPath());
        // 上传目的路径的文件名
        List<String> fileNames = subFileTransferReq.stream().map(SubFileTransferReq::getDstFileName).collect(toList());
        lendTransBo.setContractNames(fileNames);

        // 不需要授信前上传资料
        processContext.addFact(CREDIT_BEFORE_UPLOAD_INFO_FLAG, YesNoEnum.NO.name());
        return createSuccessProcessResult();
    }

    private List<SubFileTransferReq> buildFileTransferReq(LendTransBo lendTransBo, String creditType) {
        List<SubFileTransferReq> fileTransferReqs;
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        // 根据场景获取lawId
        String creditScene = lendTransBo.getDataJson().getString(CREDIT_SCREEN);
        String bizSerial = getContractLawId(lendForm, creditScene);
        try {
            List<String> oldTemplateCodes = getOldContractTemplateCodes(creditType, lendTransBo.getBank());
            List<String> newTemplateCodes = getNewContractTemplateCodes(creditType, lendTransBo.getBank());
            // 1.根据协议模版获取协议地址
            List<ContractSnapshotResponse> contractSnapshotResponses = contractService.queryNeedUploadContractInfoByCreditType(uid,
                    bizSerial, newTemplateCodes, oldTemplateCodes);
            // 按需查询协议不能为空
            if (CollectionUtils.isEmpty(contractSnapshotResponses)) {
                return Collections.emptyList();
            }
            // 2.资方文件名默认为协议code
            fileTransferReqs = contractSnapshotResponses.stream()
                    .map(contractLog -> {
                        SubFileTransferReq subFileTransferReq = fileGwTransferAdapter.subFileTransferReq(contractLog.getBucketName(), contractLog.getFilePath(),
                                contractLog.getTemplateCode() + ".pdf", contractLog.getTemplateCode());
                        // 小贷协议需要给签署时间和授权时间，根据模版不同，填充不同的时间，
                        JSONObject contractParam = new JSONObject();
                        Date createdAt = contractLog.getCreatedAt();
                        contractParam.put(SIGN_DATE, contractLog.getSealTime());
                        contractParam.put(AUTH_DATE, contractLog.getAuthTime());
                        contractParam.put("createdAt", createdAt);
                        contractParam.put(TEMPLATE_CODE, contractLog.getTemplateCode());
                        // key为上传给资方的sftp的文件名，value是具体的参数
                        lendTransBo.getDataJson().put(subFileTransferReq.getDstFileName(), contractParam);
                        return subFileTransferReq;
                    })
                    .collect(toList());

        } catch (Exception e) {
            log.warn("获取协议系统协议路径异常, {}", lendTransBo.getBizSerial(), e);
            return Collections.emptyList();
        }
        return fileTransferReqs;
    }

    private List<String> getNewContractTemplateCodes(String creditType, String bank) {
        List<String> result = new ArrayList<>();
        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(bank);
        List<String> templateCodes = Splitter.on(",").splitToList(bankInfoConfig.getNeedUploadCreditContractList());
        if (RH.equals(creditType)) {
            result.add(templateCodes.get(0));
        } else if (CREDIT.equals(creditType)) {
            result.add(templateCodes.get(1));
        }
        return result;
    }

    /**
     * 根据场景获取老模版key
     * @return
     */
    private List<String> getOldContractTemplateCodes(String creditType, String bank) {
        BankInfoConfig config = bankInfoConfigs.getBankInfoConfig().get(bank);
        String[] contractGroups = config.getXdrhzxContractList().split("#");
        List<String> rhCodes = Splitter.on(",").splitToList(contractGroups[0]);
        List<String> zxCodes = Splitter.on(",").splitToList(contractGroups[1]);
        return RH.equals(creditType) ? rhCodes :
                CREDIT.equals(creditType) ? zxCodes :
                        Collections.emptyList();
    }


    /**
     * 检查并返回SubFileTransferReq
     *
     * @param contractFileReq 协议Req
     * @param imageFileReq    影像Req
     * @param lendTransBo     lendTransBo
     * @param bankInfoConfig  配置信息
     * @return {@link List }<{@link SubFileTransferReq }>
     */
    private Tuple<Boolean, List<SubFileTransferReq>> checkAndReturnContractFileReq(List<SubFileTransferReq> contractFileReq,
                                                                                   List<SubFileTransferReq> imageFileReq,
                                                                                   LendTransBo lendTransBo,
                                                                                   BankInfoConfig bankInfoConfig) {
        List<SubFileTransferReq> subFileTransferReq = new ArrayList<>();
        String creditScene = lendTransBo.getDataJson().getString(CREDIT_SCREEN);
        if (CollectionUtils.isEmpty(contractFileReq) &&
                !BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(lendTransBo.getBizSupport())) {
            LogMonitorUtil.monitor(LogMonitorEnum.FOCUS_LOAN_XD_MISS_CONTRACT, lendTransBo.getUid());
            log.info("{}协议不能为空！", creditScene);
            return new Tuple<>(false, null);
        }
        subFileTransferReq.addAll(contractFileReq);
        subFileTransferReq.addAll(imageFileReq);
        // 增加校验协议是否有过期，当前时间是否在授权时间加一年有效期内
        boolean isNeed = standardGrayChecker.support(StandardBusinessTypeEnum.CONTRACT_EFFECTIVE_TIME_CHECK.name(),
                lendTransBo.getBank(), lendTransBo.getUid(), null);
        if (isNeed && CollectionUtils.isNotEmpty(contractFileReq)
                && !checkContractEffectiveTime(contractFileReq, lendTransBo, bankInfoConfig)) {
            log.info("协议有效期异常，待重试");
            return new Tuple<>(false, null);
        }
        subFileTransferReq = subFileTransferReq.stream()
                .filter(req -> StringUtils.isNotBlank(req.getSrcFileId()))
                .collect(toList());
        return new Tuple<>(true, subFileTransferReq);
    }

    /**
     * 做文件gw传输
     *
     * @param lendTransBo     借出trans bo
     * @param contractFileReq 合同文件要求
     * @return {@link FileGwTransferResp }
     */
    private FileGwTransferResp doFileGwTransfer(LendTransBo lendTransBo, List<SubFileTransferReq> contractFileReq) {
        String screen = lendTransBo.getBank() + "." + lendTransBo.getBizSupport().name();
        // 根据场景获取文件网关id
        String interfaceId = configs.getLendFileTranserConfig().get(screen);
        return fileGwTransferAdapter.fileTransfer(lendTransBo.getBizSerial(), interfaceId, contractFileReq, buildExtFields(lendTransBo));
    }

    /**
     * 构建影像子文件传输要求
     *
     * @param lendTransBo    lendTransBo
     * @param processContext processContext
     * @return {@link List }<{@link SubFileTransferReq }>
     */
    private List<SubFileTransferReq> buildImageFileTransferReq(LendTransBo lendTransBo, ProcessContext<LendTransBo> processContext,BankInfoConfig bankInfoConfig) {
        if (processContext.getFacts().containsKey(DecisionInputConstant.FACT_IS_FIRST_CREDIT)
                && YesNoEnum.NO.name().equals(processContext.getFacts().get(DecisionInputConstant.FACT_IS_FIRST_CREDIT))) {
            return Collections.emptyList();
        }
        List<SubFileTransferReq> contractFileReq = new ArrayList<>();
        List<SubFileTransferReq> imageTransferReqs = new ArrayList<>();
        Map<String, Object> factsMap = processContext.getFacts();
        if (factsMap.containsKey(NEED_CREDIT_APPLY) && YesNoEnum.YES.name().equals(factsMap.get(NEED_CREDIT_APPLY))
                || BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(lendTransBo.getBizSupport())) {
            // 执行场景
            factsMap.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT);
            // 直接阶段,前后
            factsMap.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
            // 获取身份证影像 + 活体
            imageTransferReqs = idImageLivePhotoSubTransferReqBuilder.buildSubFileTransferReq(lendTransBo, processContext.getFacts());
        }
        if (CollectionUtils.isNotEmpty(imageTransferReqs)) {
            contractFileReq.addAll(imageTransferReqs);
        }

        // 影像bucket，有些时候桶名是空的，这个时候使用配置的桶名
        contractFileReq.stream().filter(c -> StringUtils.isBlank(c.getS3Bucket())).forEach(c -> {
            if (StringUtils.isNotBlank(bankInfoConfig.getImageBucket())) {
                c.setS3Bucket(bankInfoConfig.getImageBucket());
            }
        });

        return contractFileReq;
    }

    /**
     * 检验获取的协议，是否是最新的，根据授权时间判断
     *
     * @param contractFileReq
     * @param lendTransBo
     * @return
     */
    private boolean checkContractEffectiveTime(List<SubFileTransferReq> contractFileReq, LendTransBo lendTransBo, BankInfoConfig bankInfoConfig) {
        boolean checkEffectiveTimeResult = true;
        for (SubFileTransferReq subFileTransferReq : contractFileReq) {
            JSONObject contractParam = lendTransBo.getDataJson().getJSONObject(subFileTransferReq.getDstFileName());
            Date authDate = contractParam.getDate(SIGN_DATE);
            if (DateUtils.compareDate(new Date(), new DateTime(authDate).plusDays(bankInfoConfig.getContractEffectiveTime()).toDate()) > 0) {
                checkEffectiveTimeResult = false;
                log.info("流水号 = {}, 协议编号 = {}, 协议已过期，需重新生成", lendTransBo.getBizSerial(), subFileTransferReq.getDstFileName());
            }
        }
        return checkEffectiveTimeResult;
    }

    /**
     * 文件网关扩展参数
     *
     * @param lendTransBo
     * @return
     */
    private Map<String, Object> buildExtFields(LendTransBo lendTransBo) {
        HashMap<String, Object> extFields = Maps.newHashMap();
        extFields.put("bizDate", getBizDate(lendTransBo));
        // 授信流水号
        extFields.put("creditApplyNo", getCreditApplyNo(lendTransBo));
        // 借款流水号
        extFields.put("lendApplyNo", lendTransBo.getLendProcess().getApplyNo());
        // 影像件变更流水号
        extFields.put("idCardChangeApplyNo", lendTransBo.getDataJson() != null ? lendTransBo.getDataJson().getString("applyNo") : "");
        return extFields;
    }

    /**
     * 获取上传日期的文件夹
     *
     * @param lendTransBo
     * @return
     */
    private String getBizDate(LendTransBo lendTransBo) {
        String creditScene = lendTransBo.getDataJson().getString("creditScene");
        String stageOrderNo = lendTransBo.getStageOrderNo();
        // 贷前的环节取的是人行记录表的创建时间
        if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
            CreditPortraitWithBLOBs creditPortrait = creditPortraitService.queryCreditPortraitByBizSerial(lendTransBo.getBizSerial());

            return DateUtils.dateToString(creditPortrait.getCreatedAt(), DateStyle.YYYYMMDD);
        }

        // 借款环节，区分贷中假小贷或贷中真小贷
        if (BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())) {
            StageOrder order = StringUtils.isNotBlank(creditScene) && CreditScene.LOAN_CENTRE.name().equals(creditScene) ?
                    stageOrderService.getStageOrderByOrderAndFund(stageOrderNo, BankEnum.FOCUS_PETTY_LOAN.name()) :
                    stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            // 没有获取到，默认当前时间
            Date bizDate = Optional.ofNullable(order.getBizDate()).orElse(new Date());
            return DateUtils.dateToString(bizDate, DateStyle.YYYYMMDD);
        }
        // 影像件变更
        if (BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(lendTransBo.getBizSupport())) {
            return DateUtils.dateToString(DateTime.now().toDate(), DateStyle.YYYYMMDD);
        }

        return null;
    }

    /**
     * 构造需要上传的资料
     * 1.先调用协议系统查询getTemplateMappings，当前场景有哪些协议，根据资方文件名不为空判断是否需要上传资方
     * 2.拿到协议code后，调用querySnapshotsInfoByRule，获取协议路径和桶名
     *
     * @param lendTransBo
     * @return
     */
    private List<SubFileTransferReq> buildContractFileTransferReq(LendTransBo lendTransBo, BankInfoConfig bankInfoConfig) {

        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        // 根据场景获取lawId
        String creditScene = lendTransBo.getDataJson().getString(CREDIT_SCREEN);

        String bizSerial = getContractLawId(lendForm, creditScene);


        try {
            // TODO 需要上传的协议配置，目前是写死，后续新增要注意添加
            // 新模版code
            List<String> templateCodes = Splitter.on(",").splitToList(bankInfoConfig.getNeedUploadCreditContractList());
            // 人行、资信模版新老code
            String[] split = bankInfoConfig.getXdrhzxContractList().split("#");
            List<String> rhContractCodes = Splitter.on(",").splitToList(split[0]);
            List<String> zxContractCodes = Splitter.on(",").splitToList(split[1]);
            // 1.根据协议模版获取协议地址
            List<ContractSnapshotResponse> contractSnapshotResponses = contractService.queryNeedUploadContractInfo(uid, bizSerial, templateCodes,
                    rhContractCodes, zxContractCodes);
            if (CollectionUtils.isEmpty(contractSnapshotResponses)) {
                return Collections.emptyList();
            }

            // 2.资方文件名默认为协议code
            return contractSnapshotResponses.stream()
                    .map(contractLog -> {
                        SubFileTransferReq subFileTransferReq = fileGwTransferAdapter.subFileTransferReq(contractLog.getBucketName(), contractLog.getFilePath(),
                                contractLog.getTemplateCode() + ".pdf", contractLog.getTemplateCode());
                        // 小贷协议需要给签署时间和授权时间，根据模版不同，填充不同的时间，
                        JSONObject contractParam = new JSONObject();
                        Date createdAt = contractLog.getCreatedAt();
                        contractParam.put(SIGN_DATE, contractLog.getSealTime());
                        contractParam.put(AUTH_DATE, contractLog.getAuthTime());
                        contractParam.put("createdAt", createdAt);
                        contractParam.put(TEMPLATE_CODE, contractLog.getTemplateCode());
                        // key为上传给资方的sftp的文件名，value是具体的参数
                        lendTransBo.getDataJson().put(subFileTransferReq.getDstFileName(), contractParam);
                        return subFileTransferReq;
                    })
                    .collect(toList());

        } catch (Exception e) {
            log.warn("获取协议系统协议路径异常, {}", lendTransBo.getBizSerial(), e);
        }

        return Collections.emptyList();
    }

    /**
     * 根据场景 获取不同的流水号
     * LOAN_FRONT：使用bizSerial
     * LOAN_CONTRE：贷中使用订单号
     * ADJUST_LIMIT：使用bizSerial
     *
     * @param lendForm
     * @param creditScene
     * @return 协议流水号
     */
    private String getContractLawId(LendForm lendForm, String creditScene) {
        if (CreditScene.LOAN_FRONT.name().equals(creditScene) || CreditScene.ADJUST_LIMIT.name().equals(creditScene)) {
            return lendForm.getBizSerial();
        }
        return lendForm.getStageOrderNo();
    }

    /**
     * 获取授信流水号
     * 优先判断有无人行申请流水，无从creditInfo表中取
     *
     * @param lendTransBo
     * @return
     */
    private String getCreditApplyNo(LendTransBo lendTransBo) {
        String creditApplyNo = null;
        if (StringUtils.isNotBlank(lendTransBo.getLendProcess().getPortraitApplyNo())) {
            creditApplyNo = lendTransBo.getLendProcess().getPortraitApplyNo();
        } else {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            if (creditInfo != null && StringUtils.isNotBlank(creditInfo.getRsv1())) {
                creditApplyNo = creditInfo.getRsv1();
            }
        }

        return creditApplyNo;
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
