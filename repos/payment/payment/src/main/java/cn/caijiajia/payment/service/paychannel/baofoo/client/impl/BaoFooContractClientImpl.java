package cn.caijiajia.payment.service.paychannel.baofoo.client.impl;

import cn.caijiajia.payment.bo.baofoo.InvokeInfoBo;
import cn.caijiajia.payment.bo.baofoo.ResponseInfoBo;
import cn.caijiajia.payment.common.constant.BaofooContractPayEnum;
import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.service.paychannel.baofoo.client.IBaoFooContractClient;
import cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.BaofooContractInnerDelegator;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooUserPayShareResultReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooUserPayShareResultResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay.BaoFooUserPayRespBuilder;
import cn.caijiajia.payment.service.paychannel.baofoo.service.config.BaoFooConfigAdapter;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/10/12
 */
@Slf4j
@Component
public class BaoFooContractClientImpl implements IBaoFooContractClient {

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private BaoFooConfigAdapter baoFooConfigAdapter;

    @Autowired
    private BaofooContractInnerDelegator baofooContractInnerDelegator;

    @Override
    public BaoFooUserPayShareResultResp userPayShareResult(BaoFooUserPayShareResultReq req) {
        validator.validate(req);
        BaoFooPayProperty property = baoFooConfigAdapter.baoFooPayConfigOfMerchantId(req.getMerchantId());
        Map<String, String> bizParams = Maps.newHashMap();
        bizParams.put("send_time", DateUtil.getNow(DateUtil.ALL));
        // 商户流水号
        bizParams.put("msg_id", req.getBizSerial());
        bizParams.put("version", "4.0.0.0");
        bizParams.put("terminal_id", property.getTerminalId());
        // 商户号
        bizParams.put("member_id", property.getMerchantId());
        // 商户提交的标识支付的唯一原订单号,对应trans_log.merchSerial
        bizParams.put("orig_trans_id", req.getOriginBizSerial());
        // 交易日期，后续根据交易日期做卡unknown置失败逻辑
        bizParams.put("orig_trade_date", DateUtil.dateToString(req.getLaunchTime(), DateUtil.ALL));
        InvokeInfoBo invokeInfoBo = InvokeInfoBo.builder()
            .property(property)
            .baofooContractPayEnum(BaofooContractPayEnum.QUERY_PAY_RESULT_FOR_SHARE)
            .bizInfoMap(bizParams)
            .build();
        ResponseInfoBo responseInfoBo = baofooContractInnerDelegator.invokeRemote(invokeInfoBo);
        return BaoFooUserPayRespBuilder.buildContractRepayShareResultResp(responseInfoBo.getRespParams(), req.getLaunchTime());
    }
}
