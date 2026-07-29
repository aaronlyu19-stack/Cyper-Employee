package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bankgateway.common.bo.NeedFaceDetectReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.FaceDetectBo;
import cn.caijiajia.fundcore.bo.common.FaceDetectResult;
import cn.caijiajia.fundcore.service.fundcore.face.FaceCheckService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description 借款是否需要增验活体照片查询process
 * @Author zhuangyusong
 * @Date 2020/8/19 2:14 下午
 **/
@Slf4j
@Component
public class FaceDetectProcess extends AutoNameProcess<FaceDetectBo> {

    @Autowired
    private FaceCheckService faceCheckService;

    /**
     * 实际业务处理逻辑
     * @param context      上下文
     * @param faceDetectBo 原始业务流程请求参数
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<FaceDetectBo> context, FaceDetectBo faceDetectBo) {
        NeedFaceDetectReq faceDetectReq = faceDetectBo.getFaceDetectReq();
        try {
            FaceDetectResult faceDetectResult = faceCheckService.getNeedFaceDetectResult(faceDetectReq);
            log.info("借款是否增验活体查询接口返回值:{}",JSONObject.toJSONString(faceDetectResult));
            faceDetectBo.setFaceDetectResp(faceCheckService.buildFaceDetectResp(faceDetectBo,faceDetectResult));
        } catch (Exception e) {
            log.warn("借款是否增验活体查询接口异常，faceDetectReq={}，detail={}", JSONObject.toJSONString(faceDetectBo), e);
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }


    /**
     * process名称
     * @return
     */
    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
