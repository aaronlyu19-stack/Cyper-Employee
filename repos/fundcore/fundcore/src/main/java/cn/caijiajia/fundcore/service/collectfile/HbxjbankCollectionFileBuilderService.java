package cn.caijiajia.fundcore.service.collectfile;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 湖北消金文件上传
 */
@Service
public class HbxjbankCollectionFileBuilderService implements ICollectionFileBuilderService {

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    @Override
    public List<SubFileTransferReq> builder(LendTransBo lendTransBo, JSONObject extraParam) {

        ImageInfoResp imageInfoResp = obtainImageInfoService.getImageInfo(lendTransBo.getLendForm().getUid());
        List<SubFileTransferReq> subFileTransferList = new ArrayList<>();

        SubFileTransferReq idCardFront = new SubFileTransferReq();
        idCardFront.setS3Bucket(imageInfoResp.getBucketName());
        idCardFront.setDstFileName(String.format("%s_001.jpg",lendTransBo.getCreditApplyNo()));
        idCardFront.setSrcFileId(imageInfoResp.getIdCardBo().getIdCardFont());

        SubFileTransferReq idCardBack = new SubFileTransferReq();
        idCardBack.setS3Bucket(imageInfoResp.getBucketName());
        idCardBack.setDstFileName(String.format("%s_002.jpg",lendTransBo.getCreditApplyNo()));
        idCardBack.setSrcFileId(imageInfoResp.getIdCardBo().getIdCardBack());

        SubFileTransferReq face = new SubFileTransferReq();
        face.setS3Bucket(imageInfoResp.getBucketName());
        face.setDstFileName(String.format("%s_003.jpg",lendTransBo.getCreditApplyNo()));
        face.setSrcFileId(imageInfoResp.getLivePhotos().get(0));

        subFileTransferList.add(idCardFront);
        subFileTransferList.add(idCardBack);
        subFileTransferList.add(face);
        return subFileTransferList;
    }
}
