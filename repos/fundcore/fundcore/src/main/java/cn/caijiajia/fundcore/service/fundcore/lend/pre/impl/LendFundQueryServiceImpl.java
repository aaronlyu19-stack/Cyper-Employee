package cn.caijiajia.fundcore.service.fundcore.lend.pre.impl;

import cn.caijiajia.bankgateway.common.bo.PreLendReq;
import cn.caijiajia.bankgateway.common.bo.PreLendResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.prelend.LendFundQueryResp;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.lend.pre.PreLendService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author 胡彪
 * @date 2020-03-17
 */
@Service
@SupportBank(value = BankEnum.CCICBANK)
public class LendFundQueryServiceImpl implements PreLendService {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public PreLendResp preLend(PreLendReq req) {
        JSONObject param = new JSONObject();
        param.put("req", req);
        LendFundQueryResp resp = fundGatewayAdaptor.sendMsg(req.getBankEnum().name(), TransCodeEnum.FUND_QUERY, param.toJSONString(), LendFundQueryResp.class);
        if (resp == null || !StatusEnum.SUCCESS.equals(resp.getStatus())) {
            throw new CjjServerException(1001, "获取放款资方失败");
        }
        return PreLendResp.builder().status(StatusEnum.SUCCESS.name()).fund(resp.getFund()).build();
    }
}
