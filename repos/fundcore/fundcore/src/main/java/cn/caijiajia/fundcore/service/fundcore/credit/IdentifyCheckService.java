package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.FenqileUploadFileResult;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import cn.caijiajia.fundcore.bo.common.UserIdentifyCheckResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.upload.UploadFileProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 用户核身service
 **/
@Slf4j
@Component
public class IdentifyCheckService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private UploadDataService uploadDataService;

    /**
     * 添加紧急联系人
     */
    public UserIdentifyCheckResult addEmergencyContact(LendTransBo lendTransBo){
        //获取用户openId
        String openId = lendTransBo.getLendProcess().getOpenId();
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        log.info("添加紧急联系人:{}",uid);
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID,uid);
        dataJson.put(GwParamKeyConstant.OPEN_ID,openId);
        dataJson.put(GwParamKeyConstant.DATA,lendTransBo.getDataJson());
        //直系亲属 1.父母 2.配偶 3.兄弟姐妹
        dataJson.put("lineal_kin_type",1);
        //1.同事 2.朋友 3.同乡
        dataJson.put("friend_type",2);

        return fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.ADD_EMERGENCY_CONTACT,
                JSONObject.toJSONString(dataJson), UserIdentifyCheckResult.class);
    }

    /**
     * 上传身份证照片
     * @return
     */
    public FenqileUploadFileResult uploadIdentifyInfo(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                .bank(lendForm.getBank())
                .idCard(lendTransBo.getLendProcess().getIdCard())
                .name(lendTransBo.getLendProcess().getCustName())
                .build();
        FenqileUploadFileResult result = uploadDataService.uploadDataForFenqile(lendForm, uploadFaceImageInfoBo,UploadFileProcess.OCR);
        return result;
    }

    /**
     * 刷脸
     * @param lendTransBo
     * @return
     */
    public FenqileUploadFileResult faceVeriry(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UploadFaceImageInfoBo uploadFaceImageInfoBo = UploadFaceImageInfoBo.builder()
                .bank(lendForm.getBank())
                .idCard(lendTransBo.getLendProcess().getIdCard())
                .name(lendTransBo.getLendProcess().getCustName())
                .build();
        FenqileUploadFileResult result = uploadDataService.uploadDataForFenqile(lendForm, uploadFaceImageInfoBo,UploadFileProcess.FACEING);
        return  result;
    }
}
