package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.CommonConstant.TERMINAL_STATUS;

@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.CONTRACT_PATH_NOTIFY)
public class ContractPathNotifyHandler extends DefaultFundgwCallbackHandler<QuotaHandleResult> {
    @Autowired
    protected StageOrderService stageOrderService;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, QuotaHandleResult result) {
        String transSerial = result.getApplyNo();
        if (StringUtils.isNotBlank(transSerial)) {
            StageOrder order = stageOrderService.getStageOrderByTransSerial(transSerial);
            if (order == null) {
                throw CommonExceptionFactory.orderNotFoundException;
            }
            return TERMINAL_STATUS.contains(order.getHbStatus()) ? null : order.getBizSerial();
        }
        return null;
    }

    @Override
    public JSONObject buildBody(QuotaHandleResult result) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("applyNo", result.getApplyNo());
        return jsonObject;
    }
}
