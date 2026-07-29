package cn.caijiajia.fundcore.service.fundcore.withdraw.impl;

import cn.caijiajia.fundcore.bo.common.WithdrawHandleResult;
import cn.caijiajia.fundcore.bo.trans.IWithdrawTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.withdraw.IWithdrawService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 通用提现服务
 *
 * @Author wangjingyuan
 * @Date 2019-09-19 18:01
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonWithdrawService implements IWithdrawService {

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    /**
     * 查询提现结果
     *
     * @param transBo
     * @return
     */
    @Override
    public WithdrawHandleResult queryResult(IWithdrawTransBo transBo) {
        String bank = transBo.getBank();
        // 附带增强参数，以区分具体业务
        JSONObject subDataJson = obtainDataFlowService.obtainDate(bank, ObtainTypeEnum.WITHDRAW_QUERY, transBo);
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.DATA, subDataJson);
        WithdrawHandleResult result = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.WITHDRAW_QUERY,
                JSONObject.toJSONString(dataJson), WithdrawHandleResult.class);
        return result;
    }

}