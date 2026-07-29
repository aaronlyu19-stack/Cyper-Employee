package cn.caijiajia.loancoreapi.feignclient.xdloancore;

import cn.caijiajia.loancore.common.constant.ApplicationFeignName;
import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq;
import cn.caijiajia.loancore.common.resp.FileIncomeNoticeResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 文件入账FeignClient
 *
 * @author wangzhicheng
 **/
@FeignClient(
        value = ApplicationFeignName.APPLICATION_FEIGN_NAME,
        path = "/" + ApplicationFeignName.APPLICATION_FEIGN_NAME
)
public interface FileIncomeClient {

    /**
     * 文件入账通知
     *
     * @param req 入账通知请求
     * @return 入账通知响应
     */
    @PostMapping(value = "/fileIncomeNotice", produces = "application/json;charset=UTF-8")
    FileIncomeNoticeResp fileIncomeNotice(@RequestBody @Valid FileIncomeNoticeReq req);

}
