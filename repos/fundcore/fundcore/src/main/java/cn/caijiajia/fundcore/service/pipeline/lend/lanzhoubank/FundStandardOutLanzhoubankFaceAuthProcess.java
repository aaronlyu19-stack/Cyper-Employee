package cn.caijiajia.fundcore.service.pipeline.lend.lanzhoubank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.FaceDetectResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;

/**
 * 兰州银行-放款前新增人脸识别接口
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutLanzhoubankFaceAuthProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private S3Service s3Service;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            String bank = lendTransBo.getBank();
            String s3path = lendTransBo.getImagesFile().get("bucketName");
            InputStream livePhoto1 = s3Service.downloadFile(s3path, lendTransBo.getImagesFile().get("livePhoto1"));
            JSONObject data = new JSONObject();
            data.put("applyNo",lendTransBo.getApplyNo());
            data.put("custName",lendTransBo.getLendForm().getCustName());
            data.put("idNo",lendTransBo.getLendForm().getIdNo());
            data.put("phoneNo",lendTransBo.getLendForm().getPhoneNo());
            data.put("photo", Base64.encode(livePhoto1));
            log.info("兰州人脸识别接口，detail={}，inputParam={}",JSONObject.toJSONString(lendTransBo),JSONObject.toJSONString(data));
            //目前暂时不管人脸识别结果，直接成功，走下一个节点
            fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.FACE_DETECT_QUERY,
                    JSONObject.toJSONString(data), FaceDetectResult.class);
        } catch (Exception e) {
            log.error("兰州人脸识别接口异常，detail={}", e);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
