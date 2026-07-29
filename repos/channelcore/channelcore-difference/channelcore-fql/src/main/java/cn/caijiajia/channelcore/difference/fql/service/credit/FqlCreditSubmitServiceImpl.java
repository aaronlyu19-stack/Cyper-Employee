package cn.caijiajia.channelcore.difference.fql.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.ExtendInfo;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlCreditApplyRequest;
import cn.caijiajia.channelcore.difference.fql.util.URLDecoderUtil;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 授权前置服务-处理图片
 */
@Service
@Slf4j
@Profile(value = {"prod", "pre", "sit"})
public class FqlCreditSubmitServiceImpl implements ICreditSubmitService {

    @Autowired
    private FqlUserImageService userImageService;


    @Override
    public String getCreditChannel() {
        return SystemConstant.FQL_ROUTENAME;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        FqlCreditApplyRequest request = JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")),
                FqlCreditApplyRequest.class);
        ExtendInfo extendInfo = request.getExtendInfoObj();
        ExtendInfo.Face face = extendInfo.getFace();
        ExtendInfo.Ocr ocr = extendInfo.getOcr();
        // 人脸
        String imageBest = URLDecoderUtil.getDecode(face.getImageBest());
        // 身份证正面
        String creditFrontUrl = URLDecoderUtil.getDecode(ocr.getCreditFrontUrl());
        // 身份证反面
        String creditBackUrl = URLDecoderUtil.getDecode(ocr.getCreditBackUrl());
        log.info("人脸 = {}, 身份证正面 = {}, 身份证反面 = {}", imageBest, creditFrontUrl, creditBackUrl);
        //转换用户图片
        List<ImgInfoResp> userImages = userImageService.getUserImages(
                imageBest, creditFrontUrl, creditBackUrl, applyRequest.getUid(), applyRequest.getChannel());
        log.info("转换用户图片 = {}", JSON.toJSONString(userImages));
        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
        return true;
    }

}
