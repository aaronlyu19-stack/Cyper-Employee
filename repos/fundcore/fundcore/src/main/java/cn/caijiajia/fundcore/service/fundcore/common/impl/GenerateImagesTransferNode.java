package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 组装影像文件上传节点，filegw上传
 */
@Slf4j
@Service
public class GenerateImagesTransferNode {

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    private static final String U_ID_BACK = "u.%s.id.back";

    private static final String U_ID_FRONT = "u.%s.id.front";

    private static final String U_ID_LIVEPHOTO = "u.%s.livephoto";

    /**
     *
     * @param uid
     * @param containsLivePhoto 是否包含活体照片
     * @param exts 扩展项,如果不为空，add到fileTransferNode的ext中，如果有重复值，优先使用外部传进来的exts
     * @return
     */
    public FileTransferNode generateImages(String bank,String uid, boolean containsLivePhoto, Map<String, Object> exts) {

        ImageInfoResp imageInfoResp = getUserImgs(uid);
        if (null == imageInfoResp) {
            return null;
        }

        return generateImages(bank,imageInfoResp,containsLivePhoto,exts);
    }

    /**
     * 单独获取活体照片
     * @param bank
     * @param uid
     * @param exts
     * @return
     */
    public FileTransferNode generateLivePhoto(String bank,String uid,Map<String, Object> exts) {
        ImageInfoResp imageInfoResp = getUserImgs(uid);
        if (null == imageInfoResp) {
            return null;
        }
        return addLivePhoto(bank, imageInfoResp, exts);
    }


    public ImageInfoResp getUserImgs(String uid) {
        try {
            return obtainImageInfoService.getImageInfo(uid);
        } catch (Exception e) {
            log.warn("获取用户影像资料文件异常,uid:{},",uid,e);
            return null;
        }
    }

    private FileTransferNode generateImages(String bank, ImageInfoResp imageInfoResp,boolean containsLivePhoto,Map<String, Object> exts) {

        if (null != imageInfoResp.getBizDate()) {
            exts.putIfAbsent("execDt", DateUtils.dateToString(imageInfoResp.getBizDate(), DateStyle.YYYYMMDD));
        }

        //身份证反面
        FileTransferNode idCardBack = addIdCardBack(bank, imageInfoResp, exts);

        //身份证正面
        FileTransferNode idCardFront = addIdCardFront(bank, imageInfoResp, exts);
        idCardBack.setNext(idCardFront);
        if (containsLivePhoto) {
            FileTransferNode livePhoto = addLivePhoto(bank, imageInfoResp, exts);
            idCardFront.setNext(livePhoto);
        }
        return idCardBack;

    }

    private FileTransferNode addIdCardBack(String bank,ImageInfoResp imageInfoResp,Map<String, Object> exts) {

        Map<String, Object> extVal = Maps.newHashMap();
        if (null != imageInfoResp.getIdCardBo() && null != imageInfoResp.getIdCardBo().getIdCardBackExt()) {
            extVal.putAll(imageInfoResp.getIdCardBo().getIdCardBackExt());
            //添加外部参数
        }
        extVal.putAll(exts);
        return buildFileTransferNode(String.format(U_ID_BACK, bank.toLowerCase()),imageInfoResp.getIdCardBo().getIdCardBack(),extVal);
    }

    private FileTransferNode addIdCardFront(String bank,ImageInfoResp imageInfoResp,Map<String, Object> exts) {

        Map<String, Object> extVal = Maps.newHashMap();
        if (null != imageInfoResp.getIdCardBo() && null != imageInfoResp.getIdCardBo().getIdCardFrontExt()) {
            extVal.putAll(imageInfoResp.getIdCardBo().getIdCardFrontExt());
        }
        extVal.putAll(exts);
        return buildFileTransferNode(String.format(U_ID_FRONT, bank.toLowerCase()),imageInfoResp.getIdCardBo().getIdCardFont(),extVal);
    }

    private FileTransferNode addLivePhoto(String bank,ImageInfoResp imageInfoResp,Map<String, Object> exts) {
        return buildFileTransferNode(String.format(U_ID_LIVEPHOTO, bank.toLowerCase()),imageInfoResp.getLivePhotos().get(0),exts);
    }

    private FileTransferNode buildFileTransferNode(String interfaceId,String fileName,Map<String, Object> exts) {

        return FileTransferNode.builder()
                .interfaceId(interfaceId)
                .bizSerial(UuidUtils.getUuid())
                .fileName(fileName)
                .ext(exts)
                .build();
    }


}
