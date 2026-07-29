package cn.caijiajia.channelcore.difference.ppd.service;

import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant.RouteName_Code;

@Service
@Slf4j
@Profile(value = {"prod", "pre", "sit"})
public class PpdCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private PpdUserImageService ppdUserImageService;

    @Override
    public String getCreditChannel() {
        return RouteName_Code;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData=applyRequest.getExtendData();
        PPdCreditApplyRequest request=JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")),PPdCreditApplyRequest.class);
        PPdCreditApplyRequest.PhotoAssayBean photoAssay=request.getPhotoAssay();
        String idCardFrontUrl=request.getIdPositive().get(0);
        String idCardBackUrl=request.getIdNegative().get(0);
        String orderNo=request.getOrderInfo().getOrderNo();
        // 获取图片并上传影像件服务
        ppdUserImageService.getUserImages(photoAssay,orderNo,idCardFrontUrl,idCardBackUrl,applyRequest.getUid());

        //身份证信息
        IdentificationInfoReq identificationInfo=IdentificationInfoReq.builder()
                .identificationNo(request.getIdNumberOCR())
                .name(request.getNameOCR())
                .identificationAddress(request.getIdAddressOCR())
                .validDate(request.getIdDueTimeOCR())
                .nation(request.getIdEthnicOCR())
                .issueGroup(request.getIdIssueOrgOCR())
                .idCardBack(null)
                .idCardFront(null)
                .build();

        applyRequest.setIdentificationInfoBO(identificationInfo);
        applyRequest.setFaceInfoBO(null);
        return true;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("PpdCreditSubmitServiceImpl start");
    }
}
