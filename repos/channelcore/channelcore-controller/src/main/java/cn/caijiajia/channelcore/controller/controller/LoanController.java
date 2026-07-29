package cn.caijiajia.channelcore.controller.controller;

import cn.caijiajia.channelcore.components.api.LoanApiService;
import cn.caijiajia.channelcore.components.common.ChannelApiTemplateService;
import cn.caijiajia.channelcore.components.service.loan.LoanConvertor;
import cn.caijiajia.channelcore.req.*;
import cn.caijiajia.channelcore.resp.ChannelResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <pre>
 * 账务相关操作
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Slf4j
@RestController
@RequestMapping("/loan")
@Api("账务相关操作")
public class LoanController {

    @Autowired
    private ChannelApiTemplateService channelApiTemplateService;

    @Autowired
    private LoanConvertor loanConvertor;

    @Autowired
    private LoanApiService loanApiService;

    /**
     * 账务同步
     *
     * @param channelRequest 请求参数
     * @return 账务同步结果
     */
    @ApiOperation("账务同步")
    @RequestMapping(value = "/sync", method = RequestMethod.POST)
    public ChannelResp syncLoan(@RequestBody @Valid ChannelRequest channelRequest) {
        return channelApiTemplateService.execute(channelRequest,
                LoanSyncRequest.class,
                (bizRequest) -> loanConvertor.convertLoanSyncBO(bizRequest),
                (bizBo) -> loanApiService.syncLoan(bizBo),
                (bizBo) -> loanConvertor.convertLoanSyncResp(bizBo));
    }
}
