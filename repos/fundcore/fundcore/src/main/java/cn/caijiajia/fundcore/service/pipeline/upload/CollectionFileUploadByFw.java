package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.collectfile.CollectionFileBuilderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.PropertyPlaceholderHelper;

import java.util.*;

@Slf4j
@Service
public class CollectionFileUploadByFw extends AutoNameProcess<LendTransBo> {

    private final PropertyPlaceholderHelper helper = new PropertyPlaceholderHelper("${", "}");

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private CollectionFileBuilderService collectionFileBuilderService;
    @Autowired
    private Configs configs;

    private static final List<String> idcardChangeBanks = Lists.newArrayList(BankEnum.ZJRCBANK.name(), BankEnum.HRBANK.name(),BankEnum.DYBANK.name());


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        //提供spi接口来支持文件集体上传服务 并且保存路口
        JSONObject jsonObject = obtainDataFlowService.obtainDate(lendTransBo.getBank(), ObtainTypeEnum.COLLECTION_FILE_UPLOAD, lendTransBo);
        List<SubFileTransferReq> builder = Lists.newArrayList();
        String msg = collectionFileBuilderService.builderV2(lendTransBo, jsonObject, builder);
        if (StringUtils.isNotBlank(msg)) {

            CreditApplyResult result = CreditApplyResult.builder()
                    .uid(lendTransBo.getLendForm().getUid())
                    .bank(lendTransBo.getLendForm().getBank())
                    .status(StatusEnum.FAIL)
                    .retMsg(msg)
                    .build();
            // 将授信结果存储到上下文中
            lendTransBo.getLendProcess().setCreditResult(result);
            processContext.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
            return next();
        }
        if (CollectionUtils.isEmpty(builder)) {
            log.warn("不进行文件上传由于 不存在需要集合上传的文件 bank={}", lendTransBo.getBank());
            return next();
        } else {
            String interfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank());
            if (StringUtils.isBlank(interfaceId)) {
                interfaceId = configs.getLendFileTranserConfig().get("DEFAULT");
            }

            // 针对身份证变更做特殊处理
            if (idcardChangeBanks.contains(lendTransBo.getBank()) && BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(lendTransBo.getBizSupport())) {
                StringBuilder stringBuilder = new StringBuilder(lendTransBo.getBank());
                String confPlusKey = stringBuilder.append(".").append(lendTransBo.getBizSupport().name()).toString();
                interfaceId = configs.getLendFileTranserConfig().get(confPlusKey);
            }

            if(BizSupportEnum.ID_CARD_CHANGE_NOTIFY.equals(lendTransBo.getBizSupport())){
                if(StringUtils.isEmpty(lendTransBo.getLendProcess().getApplyNo()) && StringUtils.isNotEmpty(lendTransBo.getLendProcess().getCreditApplyNo())){
                    lendTransBo.getLendProcess().setApplyNo(lendTransBo.getLendProcess().getCreditApplyNo());
                }
            }

            Map<String, Object> extFiledMap = new HashMap<>();
            String fileName = String.format(jsonObject.getString("fileName"), lendTransBo.getLendProcess().getCreditResult() == null ? lendTransBo.getLendProcess().getApplyNo() : lendTransBo.getLendProcess().getCreditResult().getApplyNo());

            Properties props = new Properties();
            if(StringUtils.isNotBlank(lendTransBo.getLendForm().getIdNo())) {
                props.setProperty("idNo", lendTransBo.getLendForm().getIdNo());
            }
            if(lendTransBo.getLendProcess() != null && lendTransBo.getLendProcess().getLendResult() != null &&
                    lendTransBo.getLendProcess().getLendResult().getActualLendDt() != null) {
                props.setProperty("actualLendDt", DateFormatUtil.formatYMDHmsDateTime(lendTransBo.getLendProcess().getLendResult().getActualLendDt()));
            }else{
                props.setProperty("actualLendDt", DateFormatUtil.formatYMDHmsDateTime(new Date()));
            }

            if (StringUtils.isNotBlank(lendTransBo.getLendForm().getStageOrderNo())) {
                props.setProperty("stageOrder", lendTransBo.getLendForm().getStageOrderNo());
            }
            extFiledMap.put("fileName", helper.replacePlaceholders(fileName, props));

            //紫金增加扩展选项
            extFiledMap.put("zipName", String.format(jsonObject.getString("fileName"), BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport()) ? lendTransBo.getLendProcess().getCreditApplyNo() : lendTransBo.getLendProcess().getApplyNo()));
            Date applyDate = new Date();
            lendTransBo.getDataJson().put("zjrcApplyDate", DateUtils.dateToString(applyDate, DateStyle.YYYY_MM_DD));
            extFiledMap.put("applyDate", DateUtils.dateToString(applyDate, DateStyle.YYYY_MM_DD));
            extFiledMap.put("applyNo", BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport()) ? lendTransBo.getLendProcess().getCreditApplyNo() : lendTransBo.getLendProcess().getApplyNo());
            extFiledMap.put("applyDay", StringUtils.isNotBlank(builder.get(0).getSrcFileExt()) ? builder.get(0).getSrcFileExt() : DateUtils.dateToString(applyDate, DateStyle.YYYYMMDD));
            lendTransBo.getDataJson().put("hbxjApplyDate",extFiledMap.get("applyDay"));
            extFiledMap.put("idCardChangeApplyNo", lendTransBo.getDataJson().getString("applyNo"));
            extFiledMap.put("idCardChangeApplyDate", DateUtils.stringToString(lendTransBo.getDataJson().getString("idCardChangeApplyDate"), DateStyle.YYYYMMDD));
            //区分上传的文件目录
            switch (lendTransBo.getBizSupport()) {
                case CREDIT:
                    extFiledMap.put("updateType", "credit");
                    break;
                case LEND:
                    extFiledMap.put("updateType", "loan");
                    break;
                case UPLOAD_IMAGES_FILE:
                    extFiledMap.put("updateType", "A002");
                    break;
                case UPLOAD_CREDIT_FILE:
                case UPLOAD_LEND_FILE:
                    extFiledMap.put("updateType", "A003");
                    break;
                default:
            }

            if (Objects.equals(BankEnum.ZJRCBANK.name(), lendTransBo.getBank())) {
                return zjrcbankTransfer(extFiledMap, builder, interfaceId);
            }

            FileGwTransferResp transfer = fileGwTransferAdapter.transfer(FileGwTransferReq.builder().extField(extFiledMap).bizSerial(UUID.randomUUID().toString()).interfaceId(interfaceId).subFileTransferReqs(builder).build());
            lendTransBo.setCollectionFilePath(fileName);
            if (transfer != null
                    && transfer.isAccept()
                    && "2000".equals(transfer.getCode())) {
                lendTransBo.setCollectionFilePath(transfer.getDstPath());
                return next();
            } else {
                return pause(transfer != null ? transfer.getDesc() : "请求异常网关返回未空");
            }
        }
    }


    private ProcessResult zjrcbankTransfer(Map<String, Object> extFiledMap, List<SubFileTransferReq> builder, String interfaceId) {
        List<SubFileTransferReq> zjnsyhWtkksqsReqList = new ArrayList<>();
        List<SubFileTransferReq> otherReqList = new ArrayList<>();
        for (SubFileTransferReq subFileTransferReq : builder) {
            if (subFileTransferReq.getSrcFileId().contains("zjnsyh_wtkksqs")) {
                zjnsyhWtkksqsReqList.add(subFileTransferReq);
            } else {
                otherReqList.add(subFileTransferReq);
            }
        }
        String transferSuccessCode = "2000";
        if (CollectionUtils.isNotEmpty(otherReqList)) {
            FileGwTransferResp transfer = fileGwTransferAdapter.transfer(FileGwTransferReq.builder()
                    .extField(extFiledMap)
                    .bizSerial(UUID.randomUUID().toString())
                    .interfaceId(interfaceId)
                    .subFileTransferReqs(otherReqList).build());
            if (transfer == null || !transfer.isAccept() || !Objects.equals(transferSuccessCode, transfer.getCode())) {
                return pause(transfer != null ? transfer.getDesc() : "请求异常网关返回未空");
            }
        }
        if (CollectionUtils.isNotEmpty(zjnsyhWtkksqsReqList)) {
            Map<String, Object> newExtFiledMap = new HashMap<>(extFiledMap);
            newExtFiledMap.put("updateType", "dk");
            FileGwTransferResp transfer = fileGwTransferAdapter.transfer(FileGwTransferReq.builder()
                    .extField(newExtFiledMap)
                    .bizSerial(UUID.randomUUID().toString())
                    .interfaceId(interfaceId)
                    .subFileTransferReqs(zjnsyhWtkksqsReqList).build());
            if (transfer == null || !transfer.isAccept() || !Objects.equals(transferSuccessCode, transfer.getCode())) {
                return pause(transfer != null ? transfer.getDesc() : "请求异常网关返回未空");
            }
        }
        return next();
    }
}
