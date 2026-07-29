package cn.caijiajia.fundcore.service.fundcore.upload;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.file.imagetransfer.DstPathService;
import cn.caijiajia.fundcore.service.fundcore.file.imagetransfer.DstPathServiceFactory;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 影像文件上传
 *
 * @author 胡彪
 * @date 2020-03-19
 */
@Service
public class ImageFileUploadService {

    private static final String IMAGE_TRANS_KEY = "file_transfer";
    private static final String DST_PATH = "dstPath";
    private static final String INTERFACE_ID = "u.%s.image.interface";

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private DstPathServiceFactory dstPathServiceFactory;

    public BizflowResp uploadImageFileSftp(LendTransBo lendTransBo, ImageInfoResp rsp) {
        FileTransferNode fileTransferNode = buildFileTransferNode(lendTransBo, rsp);
        FileTransferBo fileTransferBo = new FileTransferBo();
        fileTransferBo.setBank(lendTransBo.getLendForm().getBank());
        fileTransferBo.setFirst(fileTransferNode);
        // 当applyNo为空时，取creditApplyNo
        String bizSerial  = !Strings.isNullOrEmpty(lendTransBo.getLendProcess().getApplyNo()) ? lendTransBo.getLendProcess().getApplyNo() : lendTransBo.getLendProcess().getCreditApplyNo();
        BizFlowReq<FileTransferBo> fileTransferBoBizFlowReq = new BizFlowReq<>();
        fileTransferBoBizFlowReq.setBizKey(IMAGE_TRANS_KEY);
        fileTransferBoBizFlowReq.setBizSerial(bizSerial);
        fileTransferBoBizFlowReq.setRequestParam(fileTransferBo);
        return bizFlowFactory.syncRunBizFlow(fileTransferBoBizFlowReq.getBizKey(), fileTransferBoBizFlowReq.getBizSerial(), fileTransferBoBizFlowReq.getFacts(), fileTransferBoBizFlowReq.getRequestParam());
    }


    private FileTransferNode buildFileTransferNode(LendTransBo lendTransBo, ImageInfoResp imageInfo) {

        String bank = lendTransBo.getLendForm().getBank();
        Map<String, String> dstPath = dstPathServiceFactory.getService(lendTransBo.getLendForm().getBank()).getDstPath(lendTransBo);

        //活体像
        List<String> livePhotos = imageInfo.getLivePhotos();
        Map<String, Object> livePhotoExt = new HashMap<>();
        livePhotoExt.put(DST_PATH, dstPath.get(DstPathService.LIVE_PHOTO));
        FileTransferNode livePhotoNode = FileTransferNode.builder()
                .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                .interfaceId(String.format(INTERFACE_ID, bank.toLowerCase()))
                .fileName(livePhotos.get(0))
                .ext(livePhotoExt)
                .build();


        //身份证反面
        String idBack = imageInfo.getIdCardBo().getIdCardBack();
        Map<String, Object> idBackExt = new HashMap<>();
        idBackExt.put(DST_PATH, dstPath.get(DstPathService.ID_BACK));

        FileTransferNode idBankNode = FileTransferNode.builder()
                .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                .interfaceId(String.format(INTERFACE_ID, bank.toLowerCase()))
                .fileName(idBack)
                .ext(idBackExt)
                .next(livePhotoNode)
                .build();

        //身份证正面
        String idFront = imageInfo.getIdCardBo().getIdCardFont();
        Map<String, Object> idFrontExt = new HashMap<>();
        idFrontExt.put(DST_PATH, dstPath.get(DstPathService.ID_FRONT));


        return FileTransferNode.builder()
                .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                .interfaceId(String.format(INTERFACE_ID, bank.toLowerCase()))
                .fileName(idFront)
                .ext(idFrontExt)
                .next(idBankNode)
                .build();
    }
}
