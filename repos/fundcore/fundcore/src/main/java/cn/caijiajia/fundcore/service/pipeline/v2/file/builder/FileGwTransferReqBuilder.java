package cn.caijiajia.fundcore.service.pipeline.v2.file.builder;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.annotation.SupportFileCollect;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

import static java.util.stream.Collectors.toList;

/**
 * 构建文件传输子类
 *
 * @Author wangjingyuan
 * @Date 2020/6/4 4:25 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileGwTransferReqBuilder implements IFileGwTransferReqBuilder {

    @Autowired
    private List<IFileGwSubTransferReqBuilder> fileGwSubTransferReqBuilders;
    @Autowired
    private Configs configs;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 构建文件传输类
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public List<FileGwTransferReq> buildFileTransferReq(LendTransBo lendTransBo, Map<String, Object> facts) {
        // 过滤文件传输构造器并封装传输内容
        List<SubFileTransferReq> totalSubReqs = fileGwSubTransferReqBuilders.stream()
                .filter(builder -> matched(builder, facts))
                .map(builder -> builder.buildSubFileTransferReq(lendTransBo))
                .filter(reqs -> !CollectionUtils.isEmpty(reqs))
                .flatMap(reqs -> reqs.stream())
                .collect(toList());
        BizSupportEnum bizSupport = lendTransBo.getBizSupport();
        Date specifiedDate = getSpecifiedDate(bizSupport, lendTransBo);
        HashMap<String, Object> extFields = Maps.newHashMap();
        extFields.put("proNo",getProNo(lendTransBo.getAssetId()));
        extFields.put("stageOrderNo",lendTransBo.getLendForm().getStageOrderNo());
        extFields.put("bizDate", DateUtils.dateToString(specifiedDate, DateStyle.YYYYMMDD));
        extFields.put("creditApplyNo", lendTransBo.getCreditApplyNo());
        extFields.put("lendApplyNo", lendTransBo.getLendProcess().getApplyNo());
        extFields.put("idNo", lendTransBo.getLendForm().getIdNo());
        extFields.put("bizSerial", lendTransBo.getLendForm().getBizSerial().replace("-", ""));
        extFields.put("applyNo", lendTransBo.getLendProcess().getCreditResult() != null ? lendTransBo.getLendProcess().getCreditResult().getApplyNo() : "");

        // 授信备用时间，优先取授信申请调用时间
        Date creditSpareDate = Optional.ofNullable(lendTransBo.getCreditApplyInvokeDate()).orElse(specifiedDate);
        extFields.put("creditSpareDate", DateUtils.dateToString(creditSpareDate, DateStyle.YYYYMMDD));

        String interfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank() + "." + bizSupport.name());

        if (BankEnum.XISHANG.name().equals(lendTransBo.getBank())){
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo());
            extFields.put("credtiBizDate", DateUtils.dateToString(specifiedDate, DateStyle.YYYYMMDD));
            extFields.put("lendBizDate", DateUtils.dateToString(stageOrder.getCreatedAt(), DateStyle.YYYYMMDD));
            lendTransBo.setCreditBizDate(DateUtils.dateToString(specifiedDate, DateStyle.YYYYMMDD));
            lendTransBo.setLendBizDate(DateUtils.dateToString(stageOrder.getCreatedAt(), DateStyle.YYYYMMDD));
        }


        if (BankEnum.YILLION.name().equals(lendTransBo.getBank())
                && lendTransBo.getDataJson() != null
                && lendTransBo.getDataJson().containsKey("yillionRePushWarrant")
                && lendTransBo.getDataJson().getBoolean("yillionRePushWarrant")) {
            interfaceId = "u.yillion.warrant.file";
        }

        //针对上传路径不同的特殊处理
        if (Strings.isNullOrEmpty(interfaceId)) {
            List<FileGwTransferReq> lists = new ArrayList<>();
            for (SubFileTransferReq req : totalSubReqs) {
                String outputKey = req.getSrcFileExt();
                String subInterfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank() + "." + bizSupport.name() + "." + outputKey);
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
        return Lists.newArrayList(FileGwTransferReq.builder()
                .bizSerial(lendTransBo.getBizSerial())
                .interfaceId(interfaceId)
                .subFileTransferReqs(totalSubReqs)
                .extField(extFields)
                .build());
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
    private boolean matched(IFileGwSubTransferReqBuilder builder, Map<String, Object> facts) {
        SupportFileCollect supportFileCollect = AnnotationUtils.findAnnotation(builder.getClass(), SupportFileCollect.class);
        String supportValue = Optional.ofNullable(supportFileCollect).map(SupportFileCollect::support).orElse(null);
        Object factValue = facts.get(supportValue);
        if (factValue != null) {
            return factValue.toString().equals(YesNoEnum.YES.name());
        }
        return false;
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
                return stageOrder.getBizDate();
            default:
                return new Date();
        }
    }
}
