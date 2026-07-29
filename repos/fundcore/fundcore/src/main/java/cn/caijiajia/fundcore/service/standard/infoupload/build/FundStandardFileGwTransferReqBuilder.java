package cn.caijiajia.fundcore.service.standard.infoupload.build;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.annotation.SupportFileCollect;
import cn.caijiajia.fundcore.bo.common.SeqGenerateRule;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.PORTRAIT_APPLY_NO;
import static java.util.stream.Collectors.toList;

/**
 * 资方标准文件转移请求生成器
 *
 * @author huchen
 * @date 2024/11/15
 */
@Slf4j
@Service
public class FundStandardFileGwTransferReqBuilder {

    @Autowired
    private List<ISubFileTransferReqBuilder> subFileTransferReqBuilders;
    @Autowired
    private Configs configs;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    private static final String CONTRACT_IMAGE_SEPARATE = "CONTRACT_IMAGE_SEPARATE";
    private static final String MULTI_ASSET_MULTI_SFTP = "MULTI_ASSET_MULTI_SFTP";
    private static final String PACKAGE_UPLOAD_BY_STAGE = "PACKAGE_UPLOAD_BY_STAGE";

    /**
     * 构建文件传输类
     *
     * @param lendTransBo  借款参数
     * @param facts facts
     * @return 文件上传Req列表
     */
    public List<FileGwTransferReq> buildFileTransferReq(LendTransBo lendTransBo, Map<String, Object> facts) {
        //job补协议的订单&&不生成协议，但需要上传协议的订单,重置CONTRACT_INFO_NEED_FOR_UPLOAD
        if(lendTransBo.isFixEsignFlag() && lendTransBo.isUploadContract()){
            facts.put(DecisionInputConstant.CONTRACT_INFO_NEED_FOR_UPLOAD,YesNoEnum.YES.name());
        }
        // 过滤文件传输构造器并封装传输内容
        List<SubFileTransferReq> totalSubReqs = subFileTransferReqBuilders.stream()
                .filter(builder -> matched(builder, facts))
                .map(builder -> builder.buildSubFileTransferReq(lendTransBo, facts))
                .filter(reqs -> !CollectionUtils.isEmpty(reqs))
                .flatMap(reqs -> reqs.stream())
                .collect(toList());
        // 如果没有需要上传的文件，就返回空
        if (CollectionUtils.isEmpty(totalSubReqs)) {
            return null;
        }

        BizSupportEnum bizSupport = lendTransBo.getBizSupport();
        Date specifiedDate = getSpecifiedDate(bizSupport, lendTransBo);
        HashMap<String, Object> extFields = Maps.newHashMap();
        //添加creditApplyId
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        String creditApplyNo = lendTransBo.getCreditApplyNo();
        if (creditInfo != null) {
            creditApplyNo = StringUtils.isBlank(creditApplyNo) ? creditInfo.getRsv1() : creditApplyNo;
            if (!Strings.isNullOrEmpty(creditInfo.getCreditNo())) {
                extFields.put("creditApplyId", creditInfo.getCreditNo());
            }
            extFields.put("creditDate",DateUtils.dateToString(getCreditAt(creditInfo), DateStyle.YYYYMMDD));
        }
        extFields.put("bizDate", DateUtils.dateToString(specifiedDate, DateStyle.YYYYMMDD));
        extFields.put("bizDateMoth", DateUtils.dateToString(specifiedDate, DateStyle.YYYYMM));
        extFields.put("creditApplyNo", creditApplyNo);
        extFields.put("lendApplyNo", lendTransBo.getLendProcess().getApplyNo());
        extFields.put("fundLendApplyNo", lendTransBo.getLendProcess().getFundLendApplyNo());
        extFields.put("idNo", lendTransBo.getLendForm().getIdNo() != null ? lendTransBo.getLendForm().getIdNo() : lendTransBo.getDataJson().getString("idNo"));
        extFields.put("bizSerial", lendTransBo.getLendForm().getBizSerial().replace("-", ""));
        extFields.put("applyNo", lendTransBo.getLendProcess().getCreditResult() != null ? lendTransBo.getLendProcess().getCreditResult().getApplyNo() : "");
        extFields.put("loanNo", lendTransBo.getLendProcess().getLendResult() != null ? lendTransBo.getLendProcess().getLendResult().getLoanNo() : "");
        extFields.put("cashDate", DateUtils.dateToString(lendTransBo.getLendProcess().getLendResult() != null ? lendTransBo.getLendProcess().getLendResult().getActualLendDt() : new Date(), DateStyle.YYYYMMDD));
        extFields.put("proNo",getProNo(lendTransBo.getAssetId()));
        //客户信息更新流水号
        extFields.put("idCardChangeApplyNo", lendTransBo.getDataJson() != null ? lendTransBo.getDataJson().getString("applyNo") : "");

        // 授信备用时间，优先取授信申请调用时间
        Date creditSpareDate = Optional.ofNullable(lendTransBo.getCreditApplyInvokeDate()).orElse(specifiedDate);
        extFields.put("creditSpareDate", DateUtils.dateToString(creditSpareDate, DateStyle.YYYYMMDD));

        if (BankEnum.NYCFC.name().equals(lendTransBo.getBank()) && BizSupportEnum.ID_CARD_CHANGE_NOTIFY == lendTransBo.getBizSupport()) {
            extFields.put("creditApplyNo", lendTransBo.getLendProcess().getApplyNo());
        }
        if (BankEnum.ZSBANK.name().equals(lendTransBo.getBank()) && BizSupportEnum.ID_CARD_CHANGE_NOTIFY == lendTransBo.getBizSupport()) {
            extFields.put("creditApplyNo", lendTransBo.getLendProcess().getCreditApplyNo());
        }
        if (BankEnum.ZHONGANBX.name().equals(lendTransBo.getBank()) && lendTransBo.getLendProcess() != null && StringUtils.isNotEmpty(lendTransBo.getLendProcess().getApplyNo())) {
            extFields.put("lendApplyDate", lendTransBo.getLendProcess().getApplyNo().substring(8, 16));
        }
        //兼容哈银独立人行逻辑
        if (BankEnum.HRBBCF.name().equals(lendTransBo.getBank())) {
            if (BizSupportEnum.CREDIT_PORTRAIT.equals(lendTransBo.getBizSupport())) {
                extFields.put("hrbbcfApplyNo", lendTransBo.getDataJson().getString(PORTRAIT_APPLY_NO));
            } else if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
                extFields.put("hrbbcfApplyNo", creditApplyNo);
            } else {
                extFields.put("hrbbcfApplyNo", lendTransBo.getLendProcess().getApplyNo());
            }
        }
        //阳光消金
        if(BankEnum.YGXJCFC.name().equals(lendTransBo.getBank())){
            extFields.put("applyNo", BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport()) ? lendTransBo.getLendProcess().getCreditApplyNo() : lendTransBo.getLendProcess().getApplyNo());
            extFields.put("applyDay",DateUtils.dateToString(specifiedDate, DateStyle.YYYYMMDD));
        }
        extFields.put("stageOrderNo", Optional.ofNullable(lendTransBo.getLendForm())
                .map(LendForm::getStageOrderNo)
                .orElse(Optional.ofNullable(lendTransBo.getLendProcess())
                        .map(LendProcessParam::getStageOrder)
                        .orElse("")));
        lendTransBo.setCreditBizDate(DateUtils.dateToString(specifiedDate, DateStyle.YYYYMMDD));

        //盛银消金
        if(BankEnum.SYXJ.name().equals(lendTransBo.getBank())){
            extFields.put("dbContractNo", Optional.ofNullable(lendTransBo.getLendProcess().getLendResult().getLoanNo()).map(loanNoStr -> loanNoStr.replaceFirst("HT", "WB")).orElse(""));
        }

        //华通
        if(BankEnum.HTBANK.name().equals(lendTransBo.getBank())){
            extFields.put("contractNo",lendTransBo.getLendProcess().getLendResult() != null ? lendTransBo.getLendProcess().getLendResult().getLoanNo() : "");
            extFields.put("applyNo", lendTransBo.getLendProcess().getApplyNo());
        }
        boolean isMultiAssetIdMultiSftp = configs.getBankAssetidList().containsKey(MULTI_ASSET_MULTI_SFTP)
                && configs.getBankAssetidList().get(MULTI_ASSET_MULTI_SFTP).contains(lendTransBo.getAssetId());
        boolean isPackageUploadByStage = packageUploadByStage(lendTransBo, facts);
        String interfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank() + "." + bizSupport.name());
        // 同一个资方 多资金包 多个sftp场景
        if (isMultiAssetIdMultiSftp) {
            interfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank() + "." + lendTransBo.getAssetId() + "." + bizSupport.name());
        }
        // 当前阶段是否打包上传
        if (isPackageUploadByStage) {
            interfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank() + "."
                    + bizSupport.name() + "." + MapUtils.getString(facts, BizFlowFactsConstants.TIME_PHASE_KEY));
        }
        if(lendTransBo.isFixEsignFlag() && configs.getLendFileTranserConfig().containsKey(lendTransBo.getBank() + "." + bizSupport.name()+ ".REPAIR")){
            interfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank() + "." + bizSupport.name()+ ".REPAIR");
        }

        //浙商银行担保文件后置,这里判断如果是放款成功走另一个interface
        if (BankEnum.ZSBANK.name().equals(lendTransBo.getBank()) && lendTransBo.getLendProcess().getLendResult() != null && lendTransBo.getLendProcess().getLendResult().getLoanNo() != null &&  BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())) {
            interfaceId = "u.zsbank.lend.after.file";
        }

        if(BankEnum.CITICCFC.name().equals(lendTransBo.getBank())
                &&  MapUtils.getString(facts,BizFlowFactsConstants.ACTION_PHASE_KEY).equals(BizSupportEnum.LEND.name())
                && MapUtils.getString(facts,BizFlowFactsConstants.TIME_PHASE_KEY).equals(BizFlowFactsConstants.BEFORE)){
            //兼容中信老逻辑
            extFields.put("lendApplyNo", Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getStageOrderNo).orElse(""));
        }

        //紫金的协议上传日期与授信/支用申请的日期为同一天
        if(BankEnum.ZJRCBANK.name().equals(lendTransBo.getBank())){
            extFields.put("applyDate", lendTransBo.getDataJson().getString("zjrcApplyDate"));
        }

        if (BankEnum.AIBANKDCP.name().equals(lendTransBo.getBank())) {
            Map<String, Map<String, SeqGenerateRule>> aibankdcpSeq = this.configs.getFundcoreSeqGenerateRule();
            if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport())) {
                SeqGenerateRule seqGenerateRule = aibankdcpSeq.get(BizSupportEnum.CREDIT.name()).get(BankEnum.AIBANKDCP.name());
                String delPrefix = lendTransBo.getCreditApplyNo().substring(seqGenerateRule.getPrefix().length());
                extFields.put("dateStr", delPrefix.substring(0, 8));
                extFields.put("fileNo", lendTransBo.getDataJson().getString("creditApplyNo"));
            }
            if (BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())) {
                SeqGenerateRule seqGenerateRule = aibankdcpSeq.get(BizSupportEnum.LEND.name()).get(BankEnum.AIBANKDCP.name());
                String delPrefix = lendTransBo.getApplyNo().substring(seqGenerateRule.getPrefix().length());
                extFields.put("dateStr", delPrefix.substring(0, 8));
            }
        }

        //影像件路径相同，协议路径不同的资方特殊处理
        if(BankEnum.NYCFC.name().equals(lendTransBo.getBank())){
            List<String> fileNameKeys = Lists.newArrayList("idCardFont", "idCardBack", "livePhoto1");
            List<FileGwTransferReq> lists = new ArrayList<>();
            List<SubFileTransferReq> imageList = totalSubReqs.stream().filter(totalSubReq ->
                    fileNameKeys.contains(totalSubReq.getSrcFileExt())
            ).collect(toList());
            totalSubReqs.removeAll(imageList);
            if (!CollectionUtils.isEmpty(imageList)){
                FileGwTransferReq imageGwTransferReq = FileGwTransferReq.builder()
                        .bizSerial(lendTransBo.getBizSerial())
                        .interfaceId("u.nycfc.credit.file.image")
                        .subFileTransferReqs(imageList)
                        .extField(extFields)
                        .build();
                lists.add(imageGwTransferReq);
                return lists;
            }
        }

        //针对多个文件上传路径不同的特殊处理
        if (Strings.isNullOrEmpty(interfaceId)) {
            List<FileGwTransferReq> lists = new ArrayList<>();
            for (SubFileTransferReq req : totalSubReqs) {
                String outputKey = req.getSrcFileExt();
                String subInterfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank() + "." + bizSupport.name() + "." + outputKey);
                if (isMultiAssetIdMultiSftp) {
                    subInterfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank() + "."
                            + lendTransBo.getAssetId() + "." + bizSupport.name() + "." + outputKey);
                }
                FileGwTransferReq fileGwTransferReq = FileGwTransferReq.builder()
                        .bizSerial(lendTransBo.getBizSerial())
                        .interfaceId(subInterfaceId)
                        .srcPath(req.getSrcFileId())
                        .subFileTransferReqs(Lists.newArrayList(req))
                        .extField(extFields)
                        .build();

                log.info("transfer interfaceId = {},fileGwTransferReq = {}", subInterfaceId, JSONObject.toJSONString(fileGwTransferReq));

                lists.add(fileGwTransferReq);
            }
            return lists;
        }
        // 协议和影像是否分开上传
        if (configs.getBankAssetidList().containsKey(CONTRACT_IMAGE_SEPARATE)
                && configs.getBankAssetidList().get(CONTRACT_IMAGE_SEPARATE).contains(lendTransBo.getBank())) {
            List<String> fileNameKeys = Lists.newArrayList("idCardFont", "idCardBack", "livePhoto1");
            List<FileGwTransferReq> lists = new ArrayList<>();
            List<SubFileTransferReq> imageList = totalSubReqs.stream().filter(totalSubReq ->
                    fileNameKeys.contains(totalSubReq.getSrcFileExt())
            ).collect(toList());
            totalSubReqs.removeAll(imageList);
            if (!CollectionUtils.isEmpty(imageList)){
                FileGwTransferReq imageGwTransferReq = FileGwTransferReq.builder()
                        .bizSerial(lendTransBo.getBizSerial())
                        .interfaceId(interfaceId + ".image")
                        .subFileTransferReqs(imageList)
                        .extField(extFields)
                        .build();
                lists.add(imageGwTransferReq);
            }
           if (!CollectionUtils.isEmpty(totalSubReqs)){
               FileGwTransferReq contractGwTransferReq = FileGwTransferReq.builder()
                       .bizSerial(lendTransBo.getBizSerial())
                       .interfaceId(interfaceId + ".contract")
                       .subFileTransferReqs(totalSubReqs)
                       .extField(extFields)
                       .build();
               lists.add(contractGwTransferReq);
           }
            return lists;
        }
        return Lists.newArrayList(FileGwTransferReq.builder()
                .bizSerial(lendTransBo.getBizSerial())
                .interfaceId(interfaceId)
                .subFileTransferReqs(totalSubReqs)
                .extField(extFields)
                .build());
    }

    /**
     * 按阶段上传包
     *
     * @param lendTransBo 借款参数
     * @param facts facts
     * @return boolean
     */
    @SuppressWarnings("unchecked")
    private boolean packageUploadByStage(LendTransBo lendTransBo, Map<String, Object> facts) {
        String bank = lendTransBo.getBank();
        if (configs.getBankProperties().containsKey(PACKAGE_UPLOAD_BY_STAGE)
                && configs.getBankProperties().get(PACKAGE_UPLOAD_BY_STAGE).containsKey(bank)) {
            Map<String, Object> stringObjectMap = configs.getBankProperties().get(PACKAGE_UPLOAD_BY_STAGE);
            List<String> fileKeys = null;
            if (stringObjectMap.get(bank) instanceof List) {
                fileKeys = (List<String>) configs.getBankProperties().get(PACKAGE_UPLOAD_BY_STAGE).get(bank);
            }
            return org.apache.commons.collections4.CollectionUtils.isNotEmpty(fileKeys) && fileKeys.contains(getFileConfigKey(facts));
        }
        return false;
    }

    /**
     * 根据assetId取项目号
     * @param assetId
     * @return
     */
    private String getProNo(String assetId) {
        return configs.getFundAssetId().containsKey(assetId) ? configs.getFundAssetId().get(assetId) : "";
    }

    /**
     * 文件传输构造器是否符合要求
     *
     * @param builder
     * @param facts
     * @return
     */
    private boolean matched(ISubFileTransferReqBuilder builder, Map<String, Object> facts) {
        SupportFileCollect supportFileCollect = AnnotationUtils.findAnnotation(builder.getClass(), SupportFileCollect.class);
        String supportValue = Optional.ofNullable(supportFileCollect).map(SupportFileCollect::support).orElse(null);
        Object factValue = facts.get(supportValue);
        if (factValue != null) {
            return factValue.toString().equals(YesNoEnum.YES.name());
        }
        return false;
    }

    /**
     * 授信时间
     * @param creditInfo
     * @return
     */
    private Date getCreditAt(CreditInfo creditInfo){
        return Optional.ofNullable(creditInfo).map(CreditInfo::getCreditAt).orElse(new Date());
    }

    /**
     * 构建指定日期
     *
     * @param bizSupport
     * @param lendTransBo
     * @return
     */
    private Date getSpecifiedDate(BizSupportEnum bizSupport, LendTransBo lendTransBo) {
        if (BankEnum.QINNOBANK.name().equals(lendTransBo.getLendForm().getBank()) || BankEnum.XMGJBANK.name().equals(lendTransBo.getLendForm().getBank())) {
            return lendTransBo.getLendProcess().getDocTime();
        }
        switch (bizSupport) {
            case CREDIT:
            case CREDIT_QUERY:
            case CREDIT_NOTIFY:
                CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                return Optional.ofNullable(creditInfo).map(CreditInfo::getUpdatedAt).orElse(new Date());
            case LEND:
            case LEND_QUERY:
            case LEND_NOTIFY:
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo());
                return stageOrder.getBizDate() != null ? stageOrder.getBizDate() : stageOrder.getCreatedAt();
            case ID_CARD_CHANGE_NOTIFY:
                return Optional.ofNullable(lendTransBo.getDataJson())
                        .map(json -> json.getDate("idCardChangeApplyDate")).orElse(new Date());
            default:
                return new Date();
        }
    }

    /**
     * 获取每个阶段文件key
     *
     * @param facts facts
     * @return 每个阶段文件key
     */
    public String getFileConfigKey(Map<String, Object> facts) {
        return MapUtils.getString(facts, BizFlowFactsConstants.ACTION_PHASE_KEY) + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE +
                MapUtils.getString(facts, BizFlowFactsConstants.TIME_PHASE_KEY);
    }

}
