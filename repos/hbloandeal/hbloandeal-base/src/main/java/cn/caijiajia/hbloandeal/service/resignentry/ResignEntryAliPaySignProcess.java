package cn.caijiajia.hbloandeal.service.resignentry;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.req.ResignEntryHandleReq;
import cn.caijiajia.hbloandeal.common.resp.ResignHandleContext;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/7/1 1:54 PM
 */
@Service
@Slf4j
public class ResignEntryAliPaySignProcess extends BaseBizFlowProcess<ResignHandleContext> {

    @Autowired
    private SignCardServiceImpl signCardService;

    @Override
    protected ProcessResult doProcess(ProcessContext<ResignHandleContext> processContext, ResignHandleContext resignHandleContext) {
        ResignEntryHandleReq req = JSON.parseObject(JSON.toJSONString(processContext.getRequestParam().getResignEntryHandleReq()), ResignEntryHandleReq.class);
        // 是否支持支付宝签约
        boolean supportSignAliPay = signCardService.supportSignAlipay(req.getUid());
        if (supportSignAliPay) {
            supportSignAliPay = !signCardService.haveBeenSignAlipay(req.getUid());
        }

        processContext.getFacts().put(HbLoandealConstants.SUPPORT_SIGN_ALI_PAY, supportSignAliPay);
        processContext.getFacts().put(HbLoandealConstants.HAD_ALI_PAY_SIGN_JUDGE, true);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
