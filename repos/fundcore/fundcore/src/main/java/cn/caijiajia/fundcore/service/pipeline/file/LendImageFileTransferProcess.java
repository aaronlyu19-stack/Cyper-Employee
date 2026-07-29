package cn.caijiajia.fundcore.service.pipeline.file;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class LendImageFileTransferProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        Map <String, String> imagesFile = lendTransBo.getImagesFile();
        //获取到通 和文件名
        FileTransferNode fileTransferProcess = getFileTransferProcess(lendTransBo);
        FileTransferBo fileTransferBo=FileTransferBo.builder().bank(lendTransBo.getBank()).first(fileTransferProcess).build();
        BizFlowReq<FileTransferBo> fileTransferBoBizFlowReq=new BizFlowReq <>();
        fileTransferBoBizFlowReq.setBizKey(configs.getContractUploadBsKey().get(lendTransBo.getBank()));
        fileTransferBoBizFlowReq.setBizSerial("lendFile"+lendTransBo.getBank()+lendTransBo.getLendForm().getUid());
        fileTransferBoBizFlowReq.setRequestParam(fileTransferBo);
        BizflowResp<FileTransferBo> bizflowResp = bizFlowFactory.syncRunBizFlow(fileTransferBoBizFlowReq.getBizKey(), fileTransferBoBizFlowReq.getBizSerial(), fileTransferBoBizFlowReq.getFacts(), fileTransferBoBizFlowReq.getRequestParam());
        //判断bizFlow是否结束
        BizFlowStatus result = bizflowResp.getResult();
        if(result.equals(BizFlowStatus.SUCCESS)){
            //返回文件路径
            Map <String, String> newMap = Maps.newHashMap();
            Set <Map.Entry <String, String>> entries = imagesFile.entrySet();
            for (Map.Entry <String, String> entry : entries) {
                FileTransferBo requestParam = bizflowResp.getRequestParam();
                Map <String, String> filePath = requestParam.getFilePath();
                String destPath = filePath.get(entry.getValue());
                newMap.put(entry.getKey()+"Dest",destPath);
            }
            imagesFile.putAll(newMap);
            return next();
        }else {
            return pause();
        }
    }


    private FileTransferNode getFileTransferProcess(LendTransBo lendTransBo){
        String interfaceId = configs.getLendFileTranserConfig().get(lendTransBo.getBank());
        if(StringUtils.isBlank(interfaceId)){
            interfaceId=configs.getLendFileTranserConfig().get("DEFAULT");
        }
        //
        FileTransferNode fileTransferNode=null;
        Map <String, String> imagesFile = lendTransBo.getImagesFile();
        String bucketName = imagesFile.get("bucketName");
        //桶名
        for (Map.Entry <String, String> entry : imagesFile.entrySet()) {
            if(entry.getKey().equals("bucketName")){
                continue;
            }
            HashMap <String, Object> map = Maps.newHashMap();
            map.put("fileName",entry.getValue()+".jpg");
            fileTransferNode= FileTransferNode.builder()
                    .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                    .interfaceId(interfaceId)
                    .fileName(entry.getValue())
                    .ext(map)
                    .next(fileTransferNode)
                    .build();
        }
        return fileTransferNode;
    }
}
