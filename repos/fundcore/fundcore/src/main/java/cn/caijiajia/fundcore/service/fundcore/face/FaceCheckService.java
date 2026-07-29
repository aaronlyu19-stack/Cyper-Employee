package cn.caijiajia.fundcore.service.fundcore.face;

import cn.caijiajia.bankgateway.common.bo.NeedFaceDetectReq;
import cn.caijiajia.bankgateway.common.resp.NeedFaceDetectResp;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.FaceDetectBo;
import cn.caijiajia.fundcore.bo.common.FaceDetectResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * @Description
 * @Author zhuangyusong
 * @Date 2020/8/19 11:43 上午
 **/
@Slf4j
@Service
public class FaceCheckService {

    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ValidationLogService validationLogService;

    public NeedFaceDetectResp needFaceDetect(NeedFaceDetectReq needFaceDetectReq) {
        log.info("借款是否需要验证人脸请求参数:{}", JSONObject.toJSONString(needFaceDetectReq));
        if (StringUtils.isAnyBlank(needFaceDetectReq.getBank(), needFaceDetectReq.getCardNo(), needFaceDetectReq.getUid())) {
            log.warn("借款是否需要验证人脸请求参数有误:{}", JSONObject.toJSONString(needFaceDetectReq));
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }

        // 获取人脸验证biz_key
        Map<String, String> faceDetectBsKeyMap = configs.getNeedFaceDetectBsKey();
        String bsKey = faceDetectBsKeyMap.get(needFaceDetectReq.getBank());
        if (StringUtils.isBlank(bsKey)) {
            bsKey = faceDetectBsKeyMap.get("DEFAULT");
        }

        // 业务流请求参数
        BizFlowReq<FaceDetectBo> executeReq = new BizFlowReq<>();
        executeReq.setBizKey(bsKey);
        executeReq.setBizSerial(UUID.randomUUID().toString());

        // 数据输入项，与远程决策有关
        Map<String, Object> facts = Maps.newHashMap();
        executeReq.setFacts(facts);

        // 业务参数
        FaceDetectBo faceDetectBo = FaceDetectBo.builder()
                .bank(needFaceDetectReq.getBank())
                .uid(needFaceDetectReq.getUid())
                .bizSupport(BizSupportEnum.FACE_DETECT)
                .faceDetectReq(needFaceDetectReq).build();
        executeReq.setRequestParam(faceDetectBo);

        // 执行业务流
        BizflowResp<FaceDetectBo> resp = bizFlowFactory.syncRunBizFlow(executeReq.getBizKey(), executeReq.getBizSerial(), executeReq.getFacts(), executeReq.getRequestParam());
        log.info("借款是否需要验证人脸process返回结果:{}", JSONObject.toJSONString(resp));

        // 获取返回结果
        NeedFaceDetectResp faceDetectResp = resp.getRequestParam().getFaceDetectResp();
        if (faceDetectResp == null) {
            throw new CjjClientException(ErrorResponse.NOT_FOUND_FACE_DETECT_CODE, ErrorResponse.NOT_FOUND_FACE_DETECT_MSG);
        }
        return faceDetectResp;
    }

    /**
     * 1.组装请求报文网关的参数
     * 2.请求资方借款是否增验活体查询接口，获取返回结果
     *
     * @param needFaceDetectReq
     * @return
     */
    public FaceDetectResult getNeedFaceDetectResult(NeedFaceDetectReq needFaceDetectReq) {
        //人脸验证取数
        Map<String, Object> params = new HashMap<>();
        params.put("uid", needFaceDetectReq.getUid());
        params.put("cardNo", needFaceDetectReq.getCardNo());
        JSONObject data = obtainDataService.obtainData(needFaceDetectReq.getBank(), ObtainTypeEnum.QUOTA, params);
        JSONObject selfData = obtainDataService.obtainDate(needFaceDetectReq.getBank(), ObtainTypeEnum.QUOTA, needFaceDetectReq);
        Optional.ofNullable(selfData).ifPresent(data::putAll);

        // 请求流水号（授信的流水号）
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .assetId(needFaceDetectReq.getAssetId())
                .bank(needFaceDetectReq.getBank())
                .uid(needFaceDetectReq.getUid())
                .build());

        // 脚本所需参数
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.DATA, data);
        dataJson.put(GwParamKeyConstant.CREDIT_NO, creditInfo.getCreditNo());
        dataJson.put(GwParamKeyConstant.FACE_DETECT_REQ, JSONObject.toJSONString(needFaceDetectReq));

        return fundGatewayAdaptor.sendMsg(needFaceDetectReq.getBank(), TransCodeEnum.FACE_DETECT_QUERY, JSONObject.toJSONString(dataJson), FaceDetectResult.class);

    }


    /**
     * 构建人脸验证资方同步返回结果并将人脸验证结果落库
     *
     * @param faceDetectBo
     * @param faceDetectResult
     * @return
     */
    public NeedFaceDetectResp buildFaceDetectResp(FaceDetectBo faceDetectBo, FaceDetectResult faceDetectResult) {
        if (null != faceDetectResult && StatusEnum.SUCCESS.name().equals(faceDetectResult.getStatus().name())) {
            Boolean needFaceDetect = Optional.ofNullable(faceDetectResult.getNeedFaceDetect()).orElse(null);
            ValidationLog validationLog = new ValidationLog();
            assert needFaceDetect != null;
            validationLog.setThirdPartyResult(Optional.of(needFaceDetect).orElse(null) ? "TRUE" : "FALSE");
            try {
                validationLogService.updateValidationLogByUidAndCardNo(validationLog, faceDetectBo.getUid(), faceDetectBo.getFaceDetectReq().getCardNo());
            } catch (Exception e) {
                log.warn("360借条人脸验证结果落库异常", e);
            }
            return NeedFaceDetectResp.builder().needFaceDetect(needFaceDetect).build();
        }
        return null;
    }


}
