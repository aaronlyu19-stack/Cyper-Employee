package cn.caijiajia.hbloandeal.service.lendv3.exit;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.req.LendExitReq;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.vipship.common.req.UpdateVipLendCouponStatusReq;
import cn.caijiajia.vipship.feignclient.VipCouponFeignClient;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.hbloandeal.common.LogMonitorUtil.EXIT_VIP_LEND_HBLOANDEAL;

@Slf4j
@Service("vipLendExitService")
public class VipLendExitService implements ILendExitService {

    @Autowired
    private VipCouponFeignClient vipCouponFeignClient;

    @Autowired
    private Configs configs;

    public static String COUPON_STATUS_DISABLED = "DISABLED";

    public static String COUPON_STATUS_DISABLED_DESC = "取消会员";

    @Override
    public void doHandle(LendExitReq req) {
        if(0 == configs.getLendVipGray()){
            return;
        }
        if (StringUtil.isNullOrEmpty(req.getVipProductCode())){
            return;
        }
        if (BooleanUtils.isFalse(req.isSelected())){
            return;
        }
        //构建log体
        Map<String,Object> result = Maps.newHashMap();
        result.put("uid",req.getUid());
        result.put("traceId", MDC.get("traceId"));
        result.put("loanLifeToken",req.getLoanLifeToken());
        result.put("frequency",1);
        MetricsLogger.logJson(EXIT_VIP_LEND_HBLOANDEAL, result);
        //调用VIP使其把相关优惠券置为不可用
        try{
            UpdateVipLendCouponStatusReq updateVipStatusReq = new UpdateVipLendCouponStatusReq();
            updateVipStatusReq.setUid(req.getUid());
            updateVipStatusReq.setLoanLifeToken(req.getLoanLifeToken());
            updateVipStatusReq.setCouponStatus(COUPON_STATUS_DISABLED);
            updateVipStatusReq.setStatusChangeReason(COUPON_STATUS_DISABLED_DESC);
            updateVipStatusReq.setVipProductCode(req.getVipProductCode());
            vipCouponFeignClient.updateVipLendCouponStatus(updateVipStatusReq);
        }catch (Exception e){
            log.info("借款退出环节-置VIP优惠券不可用流程异常:{}",req.getLoanLifeToken(),e);
        }
    }
}
