package cn.caijiajia.fundcore.service.pipeline.uniterisk;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.collectfile.CollectionFileBuilderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;

/**
 * 单独出人行建模process和授信放款分开
 *
 * Created by huangshimin on 2019-11-02.
 */
@Slf4j
public class UntieRiskCollectionFileUploadByFw extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private CollectionFileBuilderService collectionFileBuilderService;
    @Autowired
    private Configs configs;
    @Value("${aws.s3.bucketName.contract}")
    private String contractBucketName;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        //提供spi接口来支持文件集体上传服务 并且保存路口
        JSONObject jsonObject = obtainDataFlowService.obtainDate(lendTransBo.getBank(), ObtainTypeEnum.COLLECTION_FILE_UPLOAD, lendTransBo);
        List<SubFileTransferReq> builder= Lists.newArrayList();
        String msg = collectionFileBuilderService.builderV2(lendTransBo, jsonObject, builder);
        if(StringUtils.isNotBlank(msg)){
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
        if(CollectionUtils.isEmpty(builder)){
            log.warn("不进行文件上传由于 不存在需要集合上传的文件 bank={}",lendTransBo.getBank());
            return next();
        }else {
            String interfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank());
            if (StringUtils.isBlank(interfaceId)) {
                interfaceId = configs.getLendFileTranserConfig().get("DEFAULT");
            }

            Map<String, Object> extFiledMap = new HashMap<>();
            //紫金增加扩展选项
            List<String> bucketNames = Lists.transform(builder, SubFileTransferReq::getS3Bucket);
            String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
            if (BankEnum.ZJRCBANK.name().equals(lendTransBo.getBank()) &&
                    BizSupportEnum.CREDIT_PORTRAIT.equals(lendTransBo.getBizSupport())
                    && bucketNames.contains(contractBucketName)) {
                creditApplyNo = creditApplyNo + "_B";
            }

            extFiledMap.put("zipName", String.format(jsonObject.getString("fileName"), creditApplyNo));
            Date applyDate = new Date();
            lendTransBo.getDataJson().put("zjrcApplyDate", DateUtils.dateToString(applyDate, DateStyle.YYYY_MM_DD));
            extFiledMap.put("applyDate", DateUtils.dateToString(applyDate, DateStyle.YYYY_MM_DD));
            extFiledMap.put("applyNo", creditApplyNo);
            extFiledMap.put("updateType", "riskCheck");

            FileGwTransferResp transfer = fileGwTransferAdapter.transfer(FileGwTransferReq.builder().extField(extFiledMap).bizSerial(UUID.randomUUID().toString()).interfaceId(interfaceId).subFileTransferReqs(builder).build());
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
}
