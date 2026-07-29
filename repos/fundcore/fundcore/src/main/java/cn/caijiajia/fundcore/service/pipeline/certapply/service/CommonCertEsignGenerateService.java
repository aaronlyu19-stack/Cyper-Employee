package cn.caijiajia.fundcore.service.pipeline.certapply.service;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotRequest;
import cn.caijiajia.esign.common.bo.UserInfoBo;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * TODO
 *
 * @author wanweiying
 * @className CommonCertEsignGenerateService
 * @date 2025/9/11 20:00
 */
@Slf4j
@Service
public class CommonCertEsignGenerateService implements ICertEsignGenerateService {


    @Override
    public BatchCreateSnapshotRequest buildSnapshotRequest(FundCertApplyBo fundCertApplyBo, ProcessContext processContext) {
        if(Objects.isNull(fundCertApplyBo)){
            log.warn("CommonCertEsignGenerateService[协议生成申请入参异常]");
            return null;
        }
        if(Objects.isNull(fundCertApplyBo.getFundGwRequest())){
            log.warn("CommonCertEsignGenerateService[协议生成申请取数异常]");
            return null;
        }
        UserInfoBo userInfoBo = convertUserInfoBo(fundCertApplyBo);
        return BatchCreateSnapshotRequest.builder().userBo(userInfoBo).build();
    }

    private UserInfoBo convertUserInfoBo(FundCertApplyBo fundCertApplyBo){
        JSONObject data = fundCertApplyBo.getFundGwRequest();
        UserApplyInfoResp userApplyInfoResp = JSONObject.parseObject(data.getJSONObject("userApplyInfoResp").toJSONString(),UserApplyInfoResp.class);
        return UserInfoBo.builder().uid(userApplyInfoResp.getUid())
                .name(userApplyInfoResp.getName())
                .mobile(userApplyInfoResp.getMobile())
                .identificationNo(userApplyInfoResp.getIdentificationNo())
                .build();
    }
}
