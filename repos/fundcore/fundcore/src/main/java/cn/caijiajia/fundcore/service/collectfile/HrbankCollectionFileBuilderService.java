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
 * 华瑞银行文件上传
 */
@Service
public class HrbankCollectionFileBuilderService implements ICollectionFileBuilderService {

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    @Override
    public List<SubFileTransferReq> builder(LendTransBo lendTransBo, JSONObject extraParam) {

        ImageInfoResp imageInfoResp = obtainImageInfoService.getImageInfo(lendTransBo.getLendForm().getUid());
        List<SubFileTransferReq> subFileTransferList = new ArrayList<>();

        SubFileTransferReq idCardFront = new SubFileTransferReq();
        idCardFront.setS3Bucket(imageInfoResp.getBucketName());
        idCardFront.setDstFileName(String.format("%s_001.jpg",lendTransBo.getDataJson().getString("applyNo")));
        idCardFront.setSrcFileId(imageInfoResp.getIdCardBo().getIdCardFont());

        SubFileTransferReq idCardBack = new SubFileTransferReq();
        idCardBack.setS3Bucket(imageInfoResp.getBucketName());
        idCardBack.setDstFileName(String.format("%s_002.jpg",lendTransBo.getDataJson().getString("applyNo")));
        idCardBack.setSrcFileId(imageInfoResp.getIdCardBo().getIdCardBack());

        subFileTransferList.add(idCardFront);
        subFileTransferList.add(idCardBack);
        return subFileTransferList;
    }
}
