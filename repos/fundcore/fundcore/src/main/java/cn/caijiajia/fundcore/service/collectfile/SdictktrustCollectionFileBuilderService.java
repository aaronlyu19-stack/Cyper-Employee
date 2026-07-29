package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.feign.imagedata.bo.ImageDataFacePhotoBo;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 国投泰康信托客户文件
 */
@Slf4j
@Service
public class SdictktrustCollectionFileBuilderService implements ICollectionFileBuilderService {

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    @Autowired
    private ContractLogService contractLogService;

    @Override
    public List<SubFileTransferReq> builder(LendTransBo lendTransBo, JSONObject extraParam) {

        ImageInfoResp imageInfoResp = obtainImageInfoService.getImageInfo(lendTransBo.getLendForm().getUid());
        List<SubFileTransferReq> subFileTransferList = new ArrayList<>();

        SubFileTransferReq idCardFront = new SubFileTransferReq();
        idCardFront.setS3Bucket(imageInfoResp.getBucketName());
        idCardFront.setDstFileName("身份证正面复印件.jpg");
        idCardFront.setSrcFileId(imageInfoResp.getIdCardBo().getIdCardFont());

        SubFileTransferReq idCardBack = new SubFileTransferReq();
        idCardBack.setS3Bucket(imageInfoResp.getBucketName());
        idCardBack.setDstFileName("身份证反面复印件.jpg");
        idCardBack.setSrcFileId(imageInfoResp.getIdCardBo().getIdCardBack());

        SubFileTransferReq face = new SubFileTransferReq();
        if (CollectionUtils.isEmpty(imageInfoResp.getLivePhotos())) {
            log.info("国投泰康信托客户文件使用新输入项取数 livePhotos");
            ImageDataFacePhotoBo lastFacePhotoResp = getLastFacePhotoPath(lendTransBo.getLendForm().getUid());
            face.setS3Bucket(lastFacePhotoResp.getS3BucketName());
            face.setSrcFileId(String.join("/", lastFacePhotoResp.getFolderName(), lastFacePhotoResp.getPhoto1()));
        } else {
            log.info("国投泰康信托客户文件使用原有输入项取数 livePhotos 结果");
            face.setS3Bucket(imageInfoResp.getBucketName());
            face.setSrcFileId(imageInfoResp.getLivePhotos().get(0));
        }
        face.setDstFileName("人脸识别照片.jpg");

        ContractLog grzxsqsLog = contractLogService.queryContractLog(lendTransBo.getLendForm().getStageOrderNo(),
                lendTransBo.getLendForm().getAssetId().equals("SDICTKTRUST") ? "guotou_grzxsqs" : "guotou1_grzxsqs");
        SubFileTransferReq grzxsqs = new SubFileTransferReq();
        grzxsqs.setS3Bucket(grzxsqsLog.getS3Bucket());
        grzxsqs.setDstFileName("个人征信授权书.pdf");
        grzxsqs.setSrcFileId(grzxsqsLog.getS3Path());

        ContractLog grxxcjsqsLog = contractLogService.queryContractLog(lendTransBo.getLendForm().getStageOrderNo(),
                lendTransBo.getLendForm().getAssetId().equals("SDICTKTRUST") ? "guotou_grxxcjsqs" : "guotou1_grxxcjsqs");
        SubFileTransferReq grxxcjsqs = new SubFileTransferReq();
        grxxcjsqs.setS3Bucket(grxxcjsqsLog.getS3Bucket());
        grxxcjsqs.setDstFileName("个人信息采集及使用通用授权书.pdf");
        grxxcjsqs.setSrcFileId(grxxcjsqsLog.getS3Path());

        ContractLog bhgrzxsqsLog = contractLogService.queryContractLog(lendTransBo.getLendForm().getStageOrderNo(),
                "guotou1_bhgrzxsqs");
        SubFileTransferReq bhgrzxsqs = new SubFileTransferReq();
        bhgrzxsqs.setS3Bucket(bhgrzxsqsLog.getS3Bucket());
        bhgrzxsqs.setDstFileName("个人征信授权书-百行.pdf");
        bhgrzxsqs.setSrcFileId(bhgrzxsqsLog.getS3Path());

        subFileTransferList.add(idCardFront);
        subFileTransferList.add(idCardBack);
        subFileTransferList.add(face);
        subFileTransferList.add(grzxsqs);
        subFileTransferList.add(grxxcjsqs);
        subFileTransferList.add(bhgrzxsqs);

        return subFileTransferList;
    }

    private ImageDataFacePhotoBo getLastFacePhotoPath(String uid) {
        ImageDataFacePhotoBo resp = obtainImageInfoService.getLastFacePhoto(uid);
        if (resp == null || StringUtils.isBlank(resp.getS3BucketName())
                || StringUtils.isBlank(resp.getFolderName()) || StringUtils.isBlank(resp.getPhoto1())) {
            throw new CjjClientException(ErrorResponse.OBTAIN_ERROR_CODE, "用户人脸最新照片获取不到");
        }
        return resp;
    }
}
