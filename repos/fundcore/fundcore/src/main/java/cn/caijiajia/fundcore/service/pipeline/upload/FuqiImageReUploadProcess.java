package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.collectfile.CollectionFileBuilderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
@Service
@Slf4j
public class FuqiImageReUploadProcess extends AutoNameProcess<LendTransBo> {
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
        //提供spi接口来支持文件集体上传服务 并且保存路口
        lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        JSONObject jsonObject = obtainDataFlowService.obtainDate(lendTransBo.getBank(), ObtainTypeEnum.COLLECTION_FILE_UPLOAD, lendTransBo);
        List<SubFileTransferReq> builder = collectionFileBuilderService.builder(lendTransBo, jsonObject);
        if(CollectionUtils.isEmpty(builder)){
            log.warn("不进行文件上传由于 不存在需要集合上传的文件 bank={}",lendTransBo.getBank());
            return next();
        }else {
            String interfaceId = configs.getLendFileTranserConfig().get("FUQICBHB_RE_UP");
            if(StringUtils.isBlank(interfaceId)){
                interfaceId=configs.getLendFileTranserConfig().get("DEFAULT");
            }
            Map<String,Object> extFiledMap=new HashMap<>();
            String fileName=String.format(jsonObject.getString("fileName"),lendTransBo.getLendProcess().getCreditResult()==null?lendTransBo.getLendProcess().getApplyNo():lendTransBo.getLendProcess().getCreditResult().getApplyNo());
            extFiledMap.put("fileName",fileName);
            lendTransBo.setCollectionFilePath(fileName);
            FileGwTransferResp transfer = fileGwTransferAdapter.transfer(FileGwTransferReq.builder().bizSerial(UUID.randomUUID().toString()).interfaceId(interfaceId)
                    .extField(extFiledMap)
                    .subFileTransferReqs(builder).build());
            if(transfer != null
                    && transfer.isAccept()
                    && "2000".equals(transfer.getCode())){
                lendTransBo.setCollectionFilePath(transfer.getDstPath());
                return next();
            }else {
                return pause(transfer!=null?transfer.getDesc():"请求异常网关返回未空");
            }
        }
    }
}
