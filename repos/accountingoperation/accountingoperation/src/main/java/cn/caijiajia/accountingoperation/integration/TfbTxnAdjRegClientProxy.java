package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.accountingoperation.common.req.accountadjust.LoanCoreAdjustRegReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.LoanCoreAdjustRegResp;
import cn.sunline.feignclient.TfbTxnAdjRegClient;
import cn.sunline.feignclient.model.tfb.TFBTxnAdjRegReqFeign;
import cn.sunline.feignclient.model.tfb.TFBTxnAdjRegRespFeign;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/1/18 15:56
 */
@Service
@Slf4j
public class TfbTxnAdjRegClientProxy {
    @Autowired
    private TfbTxnAdjRegClient tfbTxnAdjRegClient;

    /**
     * 调用loancore调账
     * @param loanCoreAdjustRegReq
     * @return
     */
    public LoanCoreAdjustRegResp tfbTxnAdjReg(LoanCoreAdjustRegReq loanCoreAdjustRegReq) {
        //入参转换
        TFBTxnAdjRegReqFeign tfbTxnAdjRegReqFeign = JSON.parseObject(JSON.toJSONString(loanCoreAdjustRegReq), TFBTxnAdjRegReqFeign.class);
        log.info("入参转换：入参{}， {}", JSON.toJSONString(loanCoreAdjustRegReq), JSON.toJSONString(tfbTxnAdjRegReqFeign));
        // 调用接口
        TFBTxnAdjRegRespFeign tfbTxnAdjRegRespFeign = tfbTxnAdjRegClient.tfbTxnAdjReg(tfbTxnAdjRegReqFeign);
        // 出参转换
        return JSON.parseObject(JSON.toJSONString(tfbTxnAdjRegRespFeign), LoanCoreAdjustRegResp.class);
    }
}
