package cn.caijiajia.fundcore.service.pipeline.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class ImageFileLendSuccessProcess extends AutoNameProcess<LendTransBo> {


    private static final String U_ID_BACK = "u.%s.id.back";
    private static final String U_ID_FRONT = "u.%s.id.front";
    private static final String U_ID_LIVEPHOTO = "u.%s.livephoto";
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    /**
     * 授信申请
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            lendTransBo.setFileTransferBo(getFileTransferProcess(lendTransBo));
            context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.SUCCESS);
            return ProcessResult.builder().
                    processExecStatus(BizFlowStatus.SUCCESS).
                    build();
        } catch (Exception e) {
            log.warn("调用{}异常{}", getName(), e);
            return ProcessResult.builder().
                    processExecStatus(BizFlowStatus.PAUSED).
                    build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    private FileTransferBo getFileTransferProcess(LendTransBo lendTransBo) {
        FileTransferBo fileTransferBo = new FileTransferBo();
        FileTransferNode fileTransferNode = null;
        Map<String, String> imagesFile = lendTransBo.getImagesFile();
        String bank = lendTransBo.getBank();
        Date date = stageOrderService.getStageOrderByStageOrderNoThrowError(lendTransBo.getStageOrderNo()).getBizDate();
        if (date == null) {
            date = new Date();

        }
        //解决影像参数缺失
        if (imagesFile == null) {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", lendTransBo.getUid());
            JSONObject jsonObject = obtainDataFlowService.obtainData(lendTransBo.getBank(), ObtainTypeEnum.UPDATE, params);
            imagesFile = new HashMap<>(jsonObject.size());
            imagesFile.put("bucketName", jsonObject.getString("bucketName"));
            imagesFile.put("idCardFont", jsonObject.getString("idCardFont"));
            imagesFile.put("idCardBack", jsonObject.getString("idCardBack"));
            JSONArray livePhotos = jsonObject.getJSONArray("livePhotos");
            int count = 1;
            for (int i = 0; i < livePhotos.size(); i++) {
                imagesFile.put("livePhoto" + count++, livePhotos.get(i).toString());
            }
            lendTransBo.setImageBucket(jsonObject.getString("bucketName"));
            lendTransBo.setImagesFile(imagesFile);
        }
        //桶名
        for (Map.Entry<String, String> entry : imagesFile.entrySet()) {
            String interfaceId = null;
            if (entry.getKey().equals("bucketName")) {
                continue;
            } else if (entry.getKey().equals("idCardFont")) {
                interfaceId = String.format(U_ID_FRONT, bank.toLowerCase());
            } else if (entry.getKey().equals("idCardBack")) {
                interfaceId = String.format(U_ID_BACK, bank.toLowerCase());
            } else if (entry.getKey().equals("livePhoto1")) {
                interfaceId = String.format(U_ID_LIVEPHOTO, bank.toLowerCase());
            } else {
                continue;
            }
            HashMap<String, Object> map = Maps.newHashMap();
            map.put("fileName", entry.getValue() + ".jpg");
            map.put("idNo", lendTransBo.getDataJson().getString("idCardNo") != null
                    ? lendTransBo.getDataJson().getString("idCardNo")
                    : obtainUserInfoService.getUserInfo(lendTransBo.getUid()).getIdentificationNo());
            map.put("execDt", DateUtils.dateToString(date, DateStyle.YYYYMMDD));
            map.put("applyNo", lendTransBo.getApplyNo());
            fileTransferNode = FileTransferNode.builder()
                    .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                    .interfaceId(interfaceId)
                    .fileName(entry.getValue())
                    .ext(map)
                    .next(fileTransferNode)
                    .build();
        }
        fileTransferBo.setFirst(fileTransferNode);
        return fileTransferBo;
    }
}
