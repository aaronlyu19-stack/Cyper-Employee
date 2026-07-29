package cn.caijiajia.repayfront.controller;

import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyBatchUpdateDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyQueryDTO;
import cn.caijiajia.repayfront.audit.service.IPreAuditPolicyService;
import cn.caijiajia.repayfront.common.req.preauditpolicy.PreAuditPolicyBatchUpdateReq;
import cn.caijiajia.repayfront.common.req.preauditpolicy.PreAuditPolicyListReq;
import cn.caijiajia.repayfront.common.resp.preauditpolicy.PreAuditPolicyBatchUpdateResp;
import cn.caijiajia.repayfront.common.resp.preauditpolicy.PreAuditPolicyListResp;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预审规则管理控制器
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Slf4j
@RestController
@Api(description = "预审规则管理")
@RequestMapping("preAuditPolicy")
public class PreAuditPolicyController {

    @Autowired
    private IPreAuditPolicyService preAuditPolicyService;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * 查询预审规则列表
     *
     * @param req 查询请求
     * @return 规则列表
     */
    @PostMapping("/list")
    @ApiOperation("查询预审规则列表")
    @LogAopSlice(logBizKey = "repayfront")
    public PreAuditPolicyListResp getPolicyList(@RequestBody @Valid PreAuditPolicyListReq req) {
        log.info("查询预审规则列表，请求参数：{}", req);

        // 转换为内部DTO
        PreAuditPolicyQueryDTO queryDTO = modelMapper.map(req, PreAuditPolicyQueryDTO.class);

        // 调用服务层
        List<PreAuditPolicyDTO> policyDTOList = preAuditPolicyService.getPolicyList(queryDTO);

        // 转换为响应DTO
        PreAuditPolicyListResp resp = new PreAuditPolicyListResp();
        resp.setPolicies(policyDTOList.stream()
            .map(dto -> {
                PreAuditPolicyListResp.PreAuditPolicyInfo info = modelMapper.map(
                    dto, PreAuditPolicyListResp.PreAuditPolicyInfo.class);
                return info;
            })
            .collect(Collectors.toList()));

        log.info("查询预审规则列表成功，共{}条规则", resp.getPolicies().size());
        return resp;
    }

    /**
     * 批量更新预审规则
     *
     * @param req 批量更新请求
     * @return 更新结果
     */
    @PostMapping("/batchUpdate")
    @ApiOperation("批量更新预审规则")
    @LogAopSlice(logBizKey = "repayfront")
    public PreAuditPolicyBatchUpdateResp batchUpdatePolicy(@RequestBody @Valid PreAuditPolicyBatchUpdateReq req) {
        log.info("批量更新预审规则，请求参数：{}", req);

        // 转换为内部DTO
        List<PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo> ruleInfoList = req.getRules().stream()
            .map(ruleInfo -> modelMapper.map(ruleInfo, PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo.class))
            .collect(Collectors.toList());

        PreAuditPolicyBatchUpdateDTO updateDTO = PreAuditPolicyBatchUpdateDTO.builder()
            .rules(ruleInfoList)
            .operator(req.getOperator())
            .build();

        // 调用服务层，返回 true 表示全部成功，false 表示有失败
        boolean success = preAuditPolicyService.batchUpdatePolicy(updateDTO);

        // 构建响应
        PreAuditPolicyBatchUpdateResp resp = PreAuditPolicyBatchUpdateResp.builder()
            .success(success)
            .message(success ? "批量更新成功" : "批量更新失败")
            .build();

        log.info("批量更新预审规则完成，结果：{}", resp.getSuccess());

        return resp;
    }
}