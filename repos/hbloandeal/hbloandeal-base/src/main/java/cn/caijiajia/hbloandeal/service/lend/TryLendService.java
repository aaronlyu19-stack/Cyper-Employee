package cn.caijiajia.hbloandeal.service.lend;

import cn.caijiajia.hbloandeal.common.constant.LendTagEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.TryLendNextStep;
import cn.caijiajia.hbloandeal.lend.req.TryLendReq;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @ClassName TryLendService
 * @Description tryLend接口方法实现  获取可用额度，资金方，放款产品
 * @Author wangzhenbin
 * @Date 2019/6/12 1:44 PM
 * @Version 1.0
 **/
@Service
@Slf4j
public class TryLendService {

    @Autowired
    private Configs configs;

    /**
     * 预借款tryLend或借款第一步降级
     *
     * @param tryLendReq 借款请求
     * @return 借款信息
     */
    public TryLendResp tryLend(TryLendReq tryLendReq) {
        Map<String, TryLendResp.AlertInfo> lendV1DeadLineMapConfig = configs.getLendV1DeadLineMapConfig();
        TryLendResp.AlertInfo alertInfo = lendV1DeadLineMapConfig.get("DEFAULT");
        if (LendTagEnum.PREFERRED_LEND.equals(tryLendReq.getLendTagEnum())){
            alertInfo = lendV1DeadLineMapConfig.get("PREFERRED_LEND");
            return  TryLendResp.builder().alertInfo(alertInfo).tryLendNextStep(TryLendNextStep.NEXT_STEP_ALERT_TOOLTIP).build();
        }
      return  TryLendResp.builder().alertInfo(alertInfo).tryLendNextStep(TryLendNextStep.NEXT_STEP_ALERT_TOOLTIP).build();
    }
}
