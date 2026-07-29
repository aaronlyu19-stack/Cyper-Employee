package cn.caijiajia.repayfront.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.repayfront.audit.dto.mgr.input.MgrAuditPolicyPostInput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyDetailDefinitionGetOutput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyListGetOutput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyMainGetOutput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyPostOutput;
import cn.caijiajia.repayfront.audit.service.IMgrAuditPolicyService;
import cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.req.MgrAuditPolicyPostReq;
import cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.resp.MgrAuditPolicyDetailDefinitionGetResp;
import cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.resp.MgrAuditPolicyListGetResp;
import cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.resp.MgrAuditPolicyMainGetResp;
import cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.resp.MgrAuditPolicyPostResp;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.compress.utils.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@RestController
@Api(description = "审核策略管理页面")
@RequestMapping("mgr/auditPolicy")
public class RepayPolicyController {

    @Autowired
    private IMgrAuditPolicyService mgrAuditPolicyService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/main/get")
    @ApiOperation("主审核策略获取")
    public MgrAuditPolicyMainGetResp mainGet() {
        MgrAuditPolicyMainGetOutput output = mgrAuditPolicyService.fetchAuditPolicyMain();
        return modelMapper.map(output, MgrAuditPolicyMainGetResp.class);
    }

    @PostMapping("/list/get")
    @ApiOperation("审核策略列表获取")
    public MgrAuditPolicyListGetResp listGet() {
        MgrAuditPolicyListGetOutput output = mgrAuditPolicyService.fetchAuditPolicyList();
        return modelMapper.map(output, MgrAuditPolicyListGetResp.class);
    }

    @PostMapping("/definition/get")
    @ApiOperation("审核策略详情定义获取")
    public MgrAuditPolicyDetailDefinitionGetResp definitionGet() {
        MgrAuditPolicyDetailDefinitionGetOutput output = mgrAuditPolicyService.fetchAuditPolicyDefinition();
        return modelMapper.map(output, MgrAuditPolicyDetailDefinitionGetResp.class);
    }

    @PostMapping("/post")
    @ApiOperation("审核策略变更提交")
    public MgrAuditPolicyPostResp post(@RequestBody @Valid MgrAuditPolicyPostReq mgrAuditPolicyPostReq) {
        MgrAuditPolicyPostInput input = modelMapper.map(mgrAuditPolicyPostReq, MgrAuditPolicyPostInput.class);
        input.setUid(TradeUtils.nvl(input.getUid(), ParameterThreadLocal.getUid()));
        input.setPolicyList(TradeUtils.nvl(input.getPolicyList(), Lists.newArrayList()));
        MgrAuditPolicyPostOutput output = mgrAuditPolicyService.mgrUpdateAuditPolicy(input);
        return modelMapper.map(output, MgrAuditPolicyPostResp.class);
    }
}
