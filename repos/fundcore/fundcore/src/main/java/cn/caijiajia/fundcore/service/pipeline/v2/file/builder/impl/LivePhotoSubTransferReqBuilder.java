package cn.caijiajia.fundcore.service.pipeline.v2.file.builder.impl;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.annotation.SupportFileCollect;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.pipeline.v2.file.builder.AbstractFileGwSubTransferReqBuilder;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 活体照片文件获取
 *
 * @Author wangjingyuan
 * @Date 2020/5/19 5:21 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportFileCollect(support = DecisionInputConstant.FACT_LIVE_PHOTO_TO_UPLOAD)
public class LivePhotoSubTransferReqBuilder extends AbstractFileGwSubTransferReqBuilder {

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;

    /**
     * @param lendTransBo
     * @param jsonObject
     * @return
     */
    @Override
    protected List<SubFileTransferReq> buildSubFileTransferReqInternal(LendTransBo lendTransBo, JSONObject jsonObject) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", lendTransBo.getUid());
        JSONObject userApplyInfo = obtainDataFlowService.obtainData(lendTransBo.getBank(), ObtainTypeEnum.UPDATE, params);
        String bucketName = userApplyInfo.getString("bucketName");
        String idCardFont = userApplyInfo.getString("idCardFont");
        String idCardBack = userApplyInfo.getString("idCardBack");
        String livePhoto = livePhotoPath(userApplyInfo);
        // TODO 处理无活体照片的情况
        if (Strings.isNullOrEmpty(livePhoto)) {
            return Lists.newArrayList(
                    subFileTransferReq(bucketName, idCardFont, resolveValue(jsonObject.getString("idCardFont")),"idCardFont"),
                    subFileTransferReq(bucketName, idCardBack, resolveValue(jsonObject.getString("idCardBack")),"idCardBack")
            );
        }

        return Lists.newArrayList(
                subFileTransferReq(bucketName, idCardFont, resolveValue(jsonObject.getString("idCardFont")),"idCardFont"),
                subFileTransferReq(bucketName, idCardBack, resolveValue(jsonObject.getString("idCardBack")),"idCardBack"),
                subFileTransferReq(bucketName, livePhoto, resolveValue(jsonObject.getString("livePhoto1")),"livePhoto1")
        );
    }

    /**
     * 获取活体照片路径
     *
     * @param jsonObject
     * @return
     */
    private String livePhotoPath(JSONObject jsonObject) {
        JSONArray livePhotos = jsonObject.getJSONArray("livePhotos");
        for (int i = 0; i < livePhotos.size(); i++) {
            return livePhotos.get(i).toString();
        }
        return null;
    }
}
