package cn.caijiajia.fundcore.service.fundcore.repay.pre.impl;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@SupportBank(value = BankEnum.HTBANK)
public class HtbankPreRepayService extends CommonPreRepayService {

    @Autowired
    private Configs configs;

    @Override
    public PreRepayResp preRepayHandle(PreRepayReq req) {
        PreRepayResp preRepayResp = super.preRepayHandle(req);
        try {
            List<RepayReq.StagePlanBo> plans = req.getStagePlans();
            if (configs.getHtPreRepaySpecialOrderNo().contains(plans.get(0).getStageOrderNo())) {
                preRepayResp.setCanSplit(true);
            }
        } catch (Exception e) {
            log.warn("华通预还款异常，{}", JSON.toJSONString(req),e);
        }
        return preRepayResp;
    }
}
