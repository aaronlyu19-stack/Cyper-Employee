package cn.caijiajia.fundcore.service.pipeline.upload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.UploadOcrInfoResultBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 文件通知
 *
 * @Author wangjingyuan
 * @Date 2019-07-15 16:23
 * @Version 1.0
 **/
@Slf4j
@Component
public class UploadBankInfoProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        UploadOcrInfoResultBo uploadOcrInfoResultBo = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.UPLOAD_OCR_INFO, JSONObject.toJSONString(lendTransBo), UploadOcrInfoResultBo.class);
        if (uploadOcrInfoResultBo != null && StatusEnum.SUCCESS.equals(uploadOcrInfoResultBo.getStatus())) {
            return createSuccessProcessResult();
        }
        return createPausedProcessResult(uploadOcrInfoResultBo.getRetMsg());
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
