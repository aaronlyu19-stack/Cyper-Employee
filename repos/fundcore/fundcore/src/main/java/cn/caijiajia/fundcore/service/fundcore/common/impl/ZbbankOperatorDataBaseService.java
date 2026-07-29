package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.download.DownFileResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.BizStageEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class ZbbankOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public void doAfterCreditSuccess(ProcessContext context) {
        downLoadFileFromFundgw(context, "CREDIT");
    }

    public void downLoadFileFromFundgw(ProcessContext context, String phase){
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        if ("CREDIT".equals(phase)){
            lendTransBo.setCurStage(BizStageEnum.CREDIT);
        }

        log.info("众邦银行{}文件下载入参：{}", lendTransBo.getBizSerial(), JSONObject.toJSONString(lendTransBo));

        //文件下载
        //这里通过fundgw下载，并且上传到OSS
        DownFileResult downFileResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.FILE_DOWNLOAD_GW,
                JSONObject.toJSONString(lendTransBo), DownFileResult.class);

        log.info("众邦银行{}文件下载出参：{}", lendTransBo.getBizSerial(), JSONObject.toJSONString(downFileResult));

        if (Objects.nonNull(downFileResult) && StatusEnum.SUCCESS == downFileResult.getStatus()) {
            return;
        }
        throw new CjjServerException(ErrorResponse.DOWNLOAD_FILE_ERR_CODE, ErrorResponse.DOWNLOAD_FILE_ERR_MSG);
    }


    @Override
    public String getBank() {
        return BankEnum.ZBBANK.name();
    }
}
