package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.zjrcbank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * 紫金——人行征信及第三方数据查询授权书
 * Created by huangshimin on 2019-10-29.
 */
@Slf4j
@Service
public class ZjrcZxsqsContractESignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.contract}")
    private String contractBucket;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
        lendForm.setIdNo(userInfo.getIdentificationNo());
        String bizSerial = lendForm.getUid();
        //检查协议是否存在，存在就覆盖
        String fileName = "esign/zjnsyh_zxsqs/" + bizSerial + ".pdf";
        String repair = "false";
        if (s3Service.doesObjectExist(contractBucket, fileName)) {
            repair = "true";
        }
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(bizSerial)
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair(repair).build();
        Map<String, Object> params = Maps.newHashMap();
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("userName", userInfo.getName());
        params.put("signDay", new SimpleDateFormat(DateStyle.YYYY_MM_DD_CN.getValue()).format(new Date()));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
