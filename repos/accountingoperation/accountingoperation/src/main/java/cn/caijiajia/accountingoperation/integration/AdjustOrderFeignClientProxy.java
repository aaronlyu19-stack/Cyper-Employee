package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderV1Req;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderV1Resp;
import cn.caijiajia.feecalculator.rpc.feign.AdjustOrderFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AdjustOrderFeignClientProxy {
  @Autowired
  private AdjustOrderFeignClient orderFeignClient;

  public AdjustOrderV1Resp adjustOrderV1(AdjustOrderV1Req adjustOrderV1Req) {
    log.info("adjustOrderV1 = {}", JSON.toJSONString(adjustOrderV1Req));
    return orderFeignClient.adjustOrderV1(adjustOrderV1Req);
  }
}
