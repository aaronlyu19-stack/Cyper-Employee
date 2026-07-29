package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.common.OcrInfoConst.*;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.UID;

@Component
public class CheckUploadFileProcess extends AutoNameProcess<LendTransBo> {
    private static final String DEFAULT = "DEFAULT";

    @Autowired
    private S3Service s3Service;

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;

    @Autowired
    private Configs configs;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        Map<String, Object> params = Maps.newHashMap();
        params.putIfAbsent(UID, lendTransBo.getLendForm().getUid());
        JSONObject obtainData = obtainDataFlowService.obtainData(DEFAULT, ObtainTypeEnum.UPDATE, params);
        return Optional.ofNullable(obtainData).map(dataJson -> {
            if (dataJson.get(ID_CARD_FRONT) == null && dataJson.get(ID_CARD_FONT) != null) {
                dataJson.put(ID_CARD_FRONT, dataJson.get(ID_CARD_FONT));
            }
            if (checkFileIsExist(dataJson)) {
                return existPhotos(processContext, lendTransBo, obtainData);
            }
            return unexistPhotos(processContext, lendTransBo);
        }).orElseGet(() -> createPausedProcessResult("体系化取数异常"));
    }

    public boolean checkFileIsExist(JSONObject dataJson) {
        boolean haveCardFront = Optional.ofNullable(dataJson.get(ID_CARD_FRONT)).map(front -> s3Service.doesObjectExist((String)dataJson.get(BUCKET_NAME), (String) front)).orElse(false);
        boolean haveCardBack = Optional.ofNullable(dataJson.get(ID_CARD_BACK)).map(back -> s3Service.doesObjectExist((String)dataJson.get(BUCKET_NAME), (String) back)).orElse(false);
        boolean haveLivePhoto = Optional.ofNullable(dataJson.get(LIVE_PHOTOS))
                .map(livePhotos -> JSONObject.parseArray(livePhotos.toString(), String.class).stream().filter(path -> s3Service.doesObjectExist((String)dataJson.get(BUCKET_NAME), path))
                .findFirst()).map(exist -> exist.isPresent()).orElse(false);
        return haveCardFront && haveCardBack && haveLivePhoto;
    }

    public ProcessResult existPhotos(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo, JSONObject dataJson) {
        List<String> livePhotos = JSONObject.parseArray(dataJson.get(LIVE_PHOTOS).toString(), String.class).stream()
                .filter(path -> s3Service.doesObjectExist((String)dataJson.get(BUCKET_NAME), path)).collect(Collectors.toList());
        dataJson.put(LIVE_PHOTOS, livePhotos);
        lendTransBo.getDataJson().putAll(dataJson);
        processContext.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
}

    public ProcessResult unexistPhotos(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        Optional.ofNullable(lendTransBo.getLendProcess()).ifPresent(lendProcessParam ->
                lendProcessParam.setLendResult(QuotaHandleResult.builder().status(StatusEnum.FAIL).retMsg("用户的影像文件不存在").build()));
        processContext.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.FAIL);
        operatorDataBaseFactory.findConcreteService(lendTransBo.getBank()).doAfterCheckImageFail(processContext);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
