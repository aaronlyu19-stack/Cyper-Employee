package cn.caijiajia.fundcore.service.pipeline.proofapply.service;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.esign.common.bo.BatchCreateSnapshotRequest;
import cn.caijiajia.esign.common.bo.UserInfoBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class CommonProofEsignGenerateService implements IProofEsignGenerateService{

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public BatchCreateSnapshotRequest buildSnapshotRequest(CertApplyGwTransBo certApplyGwTransBo, ProcessContext processContext) {
        if(Objects.isNull(certApplyGwTransBo)){
            log.warn("CommonProofEsignGenerateService[协议生成申请入参异常]");
            return null;
        }
        if(Objects.isNull(certApplyGwTransBo.getData())){
            log.warn("CommonProofEsignGenerateService[协议生成申请取数异常]");
            return null;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(certApplyGwTransBo.getOrderNo());
        if (stageOrder == null) {
            log.warn("CommonProofEsignGenerateService[协议生成申请订单信息缺失],{}", certApplyGwTransBo);
            return null;
        }
        UserInfoBo userInfoBo = convertUserInfoBo(certApplyGwTransBo);
        return BatchCreateSnapshotRequest.builder().userBo(userInfoBo).build();
    }

    private UserInfoBo convertUserInfoBo(CertApplyGwTransBo certApplyGwTransBo){
        JSONObject data = certApplyGwTransBo.getData();
        UserApplyInfoResp userApplyInfoResp = JSONObject.parseObject(data.getJSONObject("userApplyInfoResp").toJSONString(),UserApplyInfoResp.class);
        UserInfoBo userInfoBo = UserInfoBo.builder().uid(userApplyInfoResp.getUid())
                .name(userApplyInfoResp.getName())
                .mobile(userApplyInfoResp.getMobile())
                .identificationNo(userApplyInfoResp.getIdentificationNo())
                .build();
        return userInfoBo;
    }
}
