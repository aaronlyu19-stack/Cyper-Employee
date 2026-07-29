package cn.caijiajia.fundcore.service.gateway.fundgw.callback;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Created by huangshimin on 2019-12-04.
 */
@Slf4j
@Service
@Order(value = Ordered.HIGHEST_PRECEDENCE)
public class ZjrcBankFileQueryCallbackServiceImpl implements FundGatewayCallbackService {

    private static final String INTERFACE_ID = "zjrcbank.risk.callback";

    @Autowired
    private CreditPortraitService creditPortraitService;

    @Override
    public String handle(GateWayMessageRequest request, Map<String, String> headerMap) {
        String messageBody = request.getMessageBody();
        String applyNo = "";
        try {
            if (StringUtils.isNotBlank(messageBody)) {
                DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZJRCBANK.name());
                JSONObject respData = JSONObject.parseObject(messageBody);
                applyNo = respData.getString("applyNo");
                String respInfo = respData.getString("respInfo");
                String result = respData.getString("result");
                String message = respData.getString("message");
                Integer integer = creditPortraitService.updatePortraitByCallBack(applyNo, respInfo, result, message);
                if (1 == integer) {
                    return buildRespResult("00000", "处理成功", applyNo);
                }
            }
        } catch (Exception e) {
            log.warn("紫金人行回调处理异常:{}", JSONObject.toJSONString(messageBody), e);
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

        return buildRespResult("88888", "处理失败", applyNo);
    }

    private String buildRespResult(String code, String msg, String riskApplyNo) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", code);
        jsonObject.put("msg", msg);
        jsonObject.put("data", riskApplyNo);
        return JSONObject.toJSONString(jsonObject);
    }

    @Override
    public boolean canHandle(GateWayMessageRequest request) {
        return INTERFACE_ID.equals(request.getInterfaceId());
    }
}
