package cn.caijiajia.fundcore.service.pipeline.v2.upload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.collectfile.CollectionFileBuilderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

@Slf4j
public class CollectionFileUploadByFwV2Process extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private CollectionFileBuilderService collectionFileBuilderService;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        JSONObject jsonObject = obtainDataFlowService.obtainDate(lendTransBo.getBank(), ObtainTypeEnum.COLLECTION_FILE_UPLOAD, lendTransBo);
        List<SubFileTransferReq> subFileTransferReqs= Lists.newArrayList();
        String msg = collectionFileBuilderService.builderV2(lendTransBo, jsonObject, subFileTransferReqs);
        if(StringUtils.isNotBlank(msg)){
            log.warn("bank={}, 批量上传文件异常,{}", lendTransBo.getBank(), msg);
            return next();
        }
        if(CollectionUtils.isEmpty(subFileTransferReqs)){
            log.warn("不进行文件上传由于 不存在需要集合上传的文件 bank={}",lendTransBo.getBank());
            return next();
        }else {
            String interfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank());
            FileGwTransferResp transfer = fileGwTransferAdapter.transfer(FileGwTransferReq.builder().bizSerial(UUID.randomUUID().toString()).interfaceId(interfaceId)
                    .subFileTransferReqs(subFileTransferReqs).extField(collectionFileBuilderService.getFileName(lendTransBo, jsonObject)).build());
            if(transfer != null
                    && transfer.isAccept()
                    && "2000".equals(transfer.getCode())){
                lendTransBo.getDataJson().putAll(transfer.getExtField());
                return next();
            }else {
                return pause(transfer !=null ? transfer.getDesc():"请求异常网关返回为空");
            }
        }
    }
}
