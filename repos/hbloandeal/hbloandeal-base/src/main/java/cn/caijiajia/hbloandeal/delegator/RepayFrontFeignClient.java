package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.repayfront.common.req.RepayOrderGrayReq;
import cn.caijiajia.repayfront.common.req.RepayToolCheckReq;
import cn.caijiajia.repayfront.common.req.RepaymentCheckReq;
import cn.caijiajia.repayfront.common.resp.RepayOrderGrayResp;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author shehong
 * @date 2019/7/10
 */
@FeignClient(name = "repayfront", path = "/repayfront")
public interface RepayFrontFeignClient {

    @PostMapping("/repayOrder/gray")
    RepayOrderGrayResp repayGray(@RequestBody RepayOrderGrayReq repayOrderGrayReq);

    @PostMapping("/repaySubmit/check")
    RepaymentCheckResp repayCheck(RepaymentCheckReq repaymentCheckReq);

    @PostMapping("/repayTool/check")
    RepayToolCheckResp repayToolCheck(RepayToolCheckReq repayToolCheckReq);
}
