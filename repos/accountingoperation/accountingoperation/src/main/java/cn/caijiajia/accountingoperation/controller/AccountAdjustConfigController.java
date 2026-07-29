package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonGroupBo;
import cn.caijiajia.accountingoperation.common.bo.CodeName;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustRuleBo;
import cn.caijiajia.accountingoperation.common.req.repayreserve.*;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.AdjustGroupStatusEnum;
import cn.caijiajia.accountingoperation.constant.AdjustReasonStatusEnum;
import cn.caijiajia.accountingoperation.constant.AdjustRuleStatusEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustReasonService;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustRuleService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.web.vo.TreeNode;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@Api(value = "/reserveConfig", description = "预约调整配置")
@RestController
@RequestMapping("/reserveConfig")
public class AccountAdjustConfigController {
  @Autowired
  private InnerssoVoFeignClientProxy feignClientProxy;
  @Autowired
  private AdjustReasonService adjustReasonService;
  @Autowired
  private AdjustRuleService adjustRuleService;
  @Autowired
  private Configs configs;

  @ApiOperation("保存调账原因")
  @RequestMapping(value = "/saveAdjustReason", method = RequestMethod.POST)
  public void saveAdjustReason(@RequestBody @Valid
                                   ReserveReasonReq reserveReasonReq) {
    if(StringUtils.isBlank(reserveReasonReq.getStatus())){
      reserveReasonReq.setStatus(AdjustGroupStatusEnum.ENABLE.name());
    }
    Checker.checkArgument(AdjustReasonStatusEnum.instance(reserveReasonReq.getStatus()).isPresent(), "状态枚举不正确");
    adjustReasonService.createOrUpdateReason(reserveReasonReq);
  }

  @ApiOperation("查询调账原因")
  @RequestMapping(value = "/queryAdjustReason", method = RequestMethod.POST)
  public List<RepayReverseAdjustReasonBo> queryAdjustReason(@RequestBody @Valid
                                                                  ReserveReasonGetReq reasonGetReq) {
    return adjustReasonService.findAllReason(AdjustReasonStatusEnum.instance(reasonGetReq.getStatus()).orElse(null));
  }

  @ApiOperation("保存调账组")
  @RequestMapping(value = "/saveAdjustReasonGroup", method = RequestMethod.POST)
  public void saveAdjustReasonGroup(@RequestBody @Valid
                                        ReserveReasonGroupReq groupReq) {

    List<String> codes = adjustReasonService.findAllReason(AdjustReasonStatusEnum.ENABLE)
        .stream().map(RepayReverseAdjustReasonBo::getAdjustReasonCode).collect(Collectors.toList());
    RepayReverseAdjustReasonGroupBo reasonBo = new RepayReverseAdjustReasonGroupBo();
    reasonBo.setAdjustGroupCode(groupReq.getAdjustGroupName());
    reasonBo.setAdjustGroupName(groupReq.getAdjustGroupName());
    reasonBo.setAdjustDirection(groupReq.getAdjustDirection());

    reasonBo.setReasonBoList(groupReq.getAdjustReasonNames().stream().map(it -> {
      Checker.checkArgument(codes.contains(it), "调账原因不存在或禁用");
      RepayReverseAdjustReasonBo item = new RepayReverseAdjustReasonBo();
      item.setAdjustReasonCode(it);
      item.setAdjustReasonName(it);
      return item;
    }).collect(Collectors.toList()));
    adjustReasonService.createOrUpdate(reasonBo);
  }

  @ApiOperation("查询调账分组")
  @RequestMapping(value = "/queryAdjustGroup", method = RequestMethod.POST)
  public List<RepayReverseAdjustReasonGroupBo> queryAdjustGroup(@RequestBody @Valid
                                                                      ReserveReasonGroupGetReq groupReq) {
    return adjustReasonService.findAllGroup(groupReq);
  }

  @ApiOperation("新增调账规则")
  @RequestMapping(value = "/createAdjustRule", method = RequestMethod.POST)
  public void createAdjustRule(@RequestBody @Valid
                                   ReserveAdjustRuleReq reserveAdjustRuleReq) {
    adjustRuleService.create(reserveAdjustRuleReq);
  }

  @ApiOperation("修改调账规则")
  @RequestMapping(value = "/updateAdjustRule", method = RequestMethod.POST)
  public void updateAdjustRule(@RequestBody @Valid
                                   ReserveAdjustRuleUpdateReq reserveAdjustRuleReq) {
    adjustRuleService.update(reserveAdjustRuleReq);
  }

  @ApiOperation("修改调账规则状态")
  @RequestMapping(value = "/updateAdjustRuleStatus", method = RequestMethod.POST)
  public void updateAdjustRuleStatus(@RequestBody @Valid
                                   ReserveAdjustRuleStatusUpdateReq statusUpdateReq) {
    Checker.checkArgument(AdjustRuleStatusEnum.instance(statusUpdateReq.getStatus()).isPresent(), "状态枚举不正确");
    adjustRuleService.updateStatus(statusUpdateReq);
  }

  @ApiOperation("查询调账规则")
  @RequestMapping(value = "/queryAdjustRule", method = RequestMethod.POST)
  public List<RepayReverseAdjustRuleBo> queryAdjustRule(@RequestBody @Valid
                                                            ReserveAdjustRuleQueryReq ruleQueryReq) {
    return adjustRuleService.queryRule(ruleQueryReq);
  }

  @ApiOperation("调账规则部门")
  @RequestMapping(value = "/getOrg", method = RequestMethod.GET)
  public List<CodeName> getOrg() {
    if(CollectionUtils.isEmpty(configs.getRepayReserveConfigBo().getOrgNames())){
      return Lists.newArrayList();
    }
    List<Org> orgs = feignClientProxy.findOrgs(configs.getRepayReserveConfigBo().getOrgNames());
    return orgs.stream().filter(org -> !org.getStatus().equals(Constants.ORG_DISABLE_STATUS)).map(it -> new CodeName(it.getOrgId(), it.getOrgName())).collect(Collectors.toList());
  }

  @ApiOperation("调账规则下拉框")
  @GetMapping("/getOrgV2")
  public List<CodeName> getOrgV2(){
    return adjustRuleService.getOrgV2();
  }

  @ApiOperation("检查调账规则名称")
  @PostMapping("/check-rule-name")
  public void checkRuleName(@RequestParam String ruleName){
    adjustRuleService.checkExistRuleName(ruleName);
  }

  @ApiOperation("部门树")
  @GetMapping("/department-tree")
  public TreeNode getDepartmentTree(){
    return adjustRuleService.getDepartmentTree();
  }

  @ApiOperation("上传文件")
  @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public String uploadFile(@RequestPart(value = "file") MultipartFile multipartFile) {
    return adjustRuleService.uploadFile(multipartFile);
  }
}
