package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.aspect.annotation.AdjustConfigOperationAnnotation;
import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationModuleEnum;
import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationTypeEnum;
import cn.caijiajia.accountingoperation.bo.reserverepay.RepayReverseAdjustRuleInputBo;
import cn.caijiajia.accountingoperation.bo.reserverepay.RepayReverseApproveRuleInputBo;
import cn.caijiajia.accountingoperation.common.bo.CodeName;
import cn.caijiajia.accountingoperation.common.bo.DepartmentBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustComponentRuleBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustRuleBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseApproveRuleBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.repayreserve.*;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.AdjustGroupStatusEnum;
import cn.caijiajia.accountingoperation.constant.AdjustRuleStatusEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.mapper.AdjustApproveRuleMapper;
import cn.caijiajia.accountingoperation.mapper.AdjustRuleDepartmentMappingMapper;
import cn.caijiajia.accountingoperation.mapper.AdjustRuleMapper;
import cn.caijiajia.accountingoperation.mapper.AdjustRuleWorkOrderMapper;
import cn.caijiajia.accountingoperation.proxy.AccountAdjustConfigProxy;
import cn.caijiajia.accountingoperation.service.FileUploadService;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustConfigService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateTransUtil;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.innersso.feignclient.InnerssoVoFeignClient;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.innersso.vo.User;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import cn.caijiajia.web.vo.TreeNode;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AdjustRuleService {
  @Autowired
  private Configs configs;
  @Autowired
  private AdjustRuleMapper adjustRuleMapper;
  @Autowired
  private AdjustApproveRuleMapper adjustApproveRuleMapper;
  @Autowired
  private AdjustRuleWorkOrderMapper adjustRuleWorkOrderMapper;
  @Autowired
  private AdjustRuleDepartmentMappingMapper departmentMappingMapper;
  @Autowired
  private InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;
  @Autowired
  private AdjustReasonService adjustReasonService;
  @Autowired
  private AccountAdjustConfigService adjustConfigService;
  @Autowired
  private FlowplusRpcService flowplusRpcService;
  @Autowired
  private FileUploadService fileUploadService;
  @Autowired
  private AccountAdjustConfigProxy adjustConfigProxy;
  @Autowired
  private InnerssoVoFeignClient innerssoVoFeignClient;

  private static final String FOLDER_NAME = "AdjustRuleCertificate";

  /**
   * 保存调整配置.
   */
  public void create(ReserveAdjustRuleReq adjustRuleReq) {

    //前置校验
    Checker.checkArgument(adjustRuleReq.getOverdueEndDay() >= adjustRuleReq.getOverdueBeginDay(),
        "最大逾期天数>=最小逾期天数");
    checkExistRuleName(adjustRuleReq.getRuleName());
    checkDeparmentAndOverDay(adjustRuleReq);
    AdjustReasonGroupWithBLOBs group = adjustReasonService.findGroup(adjustRuleReq.getAdjustGroupName());
    Checker.checkArgument(group != null && group.getStatus().equals(AdjustGroupStatusEnum.ENABLE.name()),
        "调账组不存在");

    AdjustRuleWorkOrder workOrder = adjustConfigProxy.saveCreateRuleWorkOrderAndLog(adjustRuleReq);
    String workOrderNo = workOrder.getWorkOrderNo();

    log.info("调账配置工单创建成功！开始发起审批流！workOrderNo{}", workOrderNo);
    //开始审批
    ProcessInstanceResp processInstanceResp;
    try {
      processInstanceResp = flowplusRpcService.startAccountAdjustRuleProcess(adjustRuleReq, workOrder, AdjustConfigOperationTypeEnum.INSERT.name());
      Checker.checkAndThrowException(processInstanceResp == null || org.apache.commons.lang3.StringUtils.isEmpty(processInstanceResp.getOrderNo()),
              "BPM审批流返回值异常！");
    } catch (Exception e) {
      adjustConfigProxy.updateWorkOrder(null, workOrderNo, WorkOrderStatusEnum.EXCEPTION);
      log.error("调用BPM审批流异常!", e);
      throw new CjjClientException(12001, "调用BPM审批流异常！", e);
    }

    adjustConfigProxy.updateWorkOrder(processInstanceResp.getOrderNo(), workOrderNo, WorkOrderStatusEnum.APPROVING);
    log.info("调账配置工单发单成功！workOrderNo:{},taskNo:{}", workOrderNo, processInstanceResp.getOrderNo());
  }


  public List<RepayReverseAdjustRuleBo> queryRule(ReserveAdjustRuleQueryReq queryReq) {
    AdjustRuleExample example = new AdjustRuleExample();
    AdjustRuleExample.Criteria criteria = example.createCriteria();
    if (StringUtils.isNotBlank(queryReq.getAdjustGroupName())) {
      criteria.andAdjustReasonGroupEqualTo(queryReq.getAdjustGroupName());
    }
    if (StringUtils.isNotBlank(queryReq.getStatus())) {
      criteria.andStatusEqualTo(queryReq.getStatus());
    }
    //过滤老规则
    criteria.andRuleNameNotEqualTo("");
    List<AdjustRuleWithBLOBs> adjustRuleWithBLOBs = adjustRuleMapper.selectByExampleWithBLOBs(example);
    if (CollectionUtils.isNotEmpty(queryReq.getDepartmentCode())) {
      List<AdjustRuleDepartmentMapping> ruleDeaprtmentMapping = adjustConfigProxy.findRuleDeaprtmentMappingV2(queryReq.getDepartmentCode());
      List<String> ruleNoList = ruleDeaprtmentMapping.stream().map(AdjustRuleDepartmentMapping::getRuleNo).collect(Collectors.toList());
      adjustRuleWithBLOBs = adjustRuleWithBLOBs.stream().filter(item->ruleNoList.contains(item.getRuleNo())).collect(Collectors.toList());
    }
    return adjustRuleWithBLOBs.stream()
        .map(this::convertRule).collect(Collectors.toList());
  }


  public RepayReverseAdjustRuleBo buildRuleBo(List<ReserveAdjustRuleComponentReq> m0Rules,
                                               List<ReserveAdjustRuleComponentReq> otherRules) {
    RepayReverseAdjustRuleBo adjustRuleBo = new RepayReverseAdjustRuleBo();
    adjustRuleBo.setM0Rules(convert(m0Rules));
    adjustRuleBo.setOtherRules(convert(otherRules));
    return adjustRuleBo;
  }

  private List<RepayReverseAdjustComponentRuleBo> convert(List<ReserveAdjustRuleComponentReq> rules) {
    return rules.stream().map(it -> new RepayReverseAdjustComponentRuleBo(it.getComponent(), it.getPercent()))
        .collect(Collectors.toList());
  }

  /**
   * 修改调账规则
   * @param updateReq   调账规则修改信息
   */
  public void update(ReserveAdjustRuleUpdateReq updateReq) {
    checkRuleWorkOrder(updateReq.getRuleNo());
    AdjustRuleWorkOrder workOrder = adjustConfigProxy.saveUpdateRuleWorkOrderAndLog(updateReq);
    String workOrderNo = workOrder.getWorkOrderNo();
    log.info("调账配置工单创建成功！开始发起审批流！workOrderNo{}", workOrderNo);
    //开始审批
    ProcessInstanceResp processInstanceResp;
    try {
      processInstanceResp = flowplusRpcService.startAccountAdjustRuleProcess(updateReq, workOrder, AdjustConfigOperationTypeEnum.UPDATE.name());
      Checker.checkAndThrowException(processInstanceResp == null || org.apache.commons.lang3.StringUtils.isEmpty(processInstanceResp.getOrderNo()),
              "BPM审批流返回值异常！");
    } catch (Exception e) {
      //更新工单表-EXCEPTION
      adjustConfigProxy.updateWorkOrder(null, workOrderNo, WorkOrderStatusEnum.EXCEPTION);
      log.error("调用BPM审批流异常!", e);
      throw new CjjClientException(12001, "调用BPM审批流异常！", e);
    }

    //更新工单表-APPROVING
    adjustConfigProxy.updateWorkOrder(processInstanceResp.getOrderNo(), workOrderNo, WorkOrderStatusEnum.APPROVING);

    log.info("调账配置工单发单成功！workOrderNo:{},taskNo:{}", workOrderNo, processInstanceResp.getOrderNo());
  }


  /**
   * 修改调账规则状态
   * @param statusUpdateReq   调账规则状态修改信息
   * @return
   */
  public void updateStatus(ReserveAdjustRuleStatusUpdateReq statusUpdateReq) {
    checkRuleWorkOrder(statusUpdateReq.getRuleNo());
    AdjustRuleWorkOrder workOrder = adjustConfigProxy.saveStatusWorkOrderAndLog(statusUpdateReq);
    String workOrderNo = workOrder.getWorkOrderNo();
    log.info("调账配置工单创建成功！开始发起审批流！workOrderNo{}", workOrderNo);

    //开始审批
    ProcessInstanceResp processInstanceResp;
    try {
      processInstanceResp = flowplusRpcService.startAccountAdjustRuleProcess(statusUpdateReq, workOrder, AdjustConfigOperationTypeEnum.ENABLE_OR_DISABLE.name());
      Checker.checkAndThrowException(processInstanceResp == null || org.apache.commons.lang3.StringUtils.isEmpty(processInstanceResp.getOrderNo()),
              "BPM审批流返回值异常！");
    } catch (Exception e) {
      //更新工单表-EXCEPTION
      adjustConfigProxy.updateWorkOrder(null, workOrderNo, WorkOrderStatusEnum.EXCEPTION);
      log.error("调用BPM审批流异常!", e);
      throw new CjjClientException(12001, "调用BPM审批流异常！", e);
    }

    //更新工单表-APPROVING
    adjustConfigProxy.updateWorkOrder(processInstanceResp.getOrderNo(), workOrderNo, WorkOrderStatusEnum.APPROVING);

    log.info("调账配置工单发单成功！workOrderNo:{},taskNo:{}", workOrderNo, processInstanceResp.getOrderNo());
  }

  private AdjustRuleWithBLOBs findByRuleNo(String ruleNo) {
    AdjustRuleExample example = new AdjustRuleExample();
    example.createCriteria().andRuleNoEqualTo(ruleNo);
    List<AdjustRuleWithBLOBs> adjustRuleWithBLOBs = adjustRuleMapper.selectByExampleWithBLOBs(example);
    Checker.checkArgument(CollectionUtils.size(adjustRuleWithBLOBs) == 1, "调账规则不存在");
    return adjustRuleWithBLOBs.get(0);
  }


  /**
   * 查询调账配置
   */
  public RepayReverseAdjustRuleBo findAdjustRule(RepayReverseAdjustRuleInputBo inputBo) {
    AdjustRuleWithBLOBs rule = findRule(inputBo);
    log.info("findAdjustRule operator={} org={} group={} days={} ruleName={}", inputBo.getOperatorId(), inputBo.getDepartmentCode(), inputBo.getAdjustReasonGroup()
            , inputBo.getCustomerExceedDays(), rule.getRuleName());
    Checker.checkArgument(StringUtils.isNotBlank(rule.getAdjustRule()), "调账规则调整配置为空");
    return convertRule(rule);
  }

  /**
   * 查询审批配置
   */
  public RepayReverseApproveRuleBo findApproveRule(RepayReverseApproveRuleInputBo inputBo) {
    AdjustApproveRuleWithBLOBs approve = findApprove(inputBo);
    if (approve == null) {
      return null;
    }
    RepayReverseApproveRuleBo approveRuleBo = JSON.parseObject(approve.getApproveRule(), RepayReverseApproveRuleBo.class);
    approveRuleBo.setDepartmentCode(approve.getDepartmentCode());
    approveRuleBo.setDepartmentName(approve.getDepartmentName());
    return approveRuleBo;
  }


  private AdjustRuleWithBLOBs findRule(RepayReverseAdjustRuleInputBo inputBo) {
    List<AdjustRuleWithBLOBs> adjustRules;
    Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
    String config = accountAdjustConfig.get("adjustRuleConfig").toString();
    List<String> roleList = (List<String>) accountAdjustConfig.get("adjustConfigRole");
    if(Constants.OPEN.equals(config) || ruleSwitch(inputBo, roleList)){
      log.info("开关打开，进入新流程");
      adjustRules = findEnableV2(inputBo.getDepartmentCode());
    }else {
      adjustRules = findEnable(inputBo.getDepartmentCode());
    }
    Checker.checkAndThrowException(CollectionUtils.isEmpty(adjustRules), "操作人所在部门没有调账权限");
    List<AdjustRuleWithBLOBs> results = adjustRules.stream().filter(it ->
        it.getAdjustReasonGroup().equals(inputBo.getAdjustReasonGroup()) &&
            (it.getOverdueBeginDay() <= inputBo.getCustomerExceedDays() && inputBo.getCustomerExceedDays() <= it.getOverdueEndDay())
        )
        .collect(Collectors.toList());
    Checker.checkArgument(CollectionUtils.size(results) == 1, "客户的最大逾期天数或调账分类不符合调账规则");
    return results.get(0);
  }

  /**
   * 灰度开发角色控制
   */
  private boolean ruleSwitch(RepayReverseAdjustRuleInputBo inputBo, List<String> roleList){
    User user = innerssoVoFeignClientProxy.showUser(inputBo.getOperatorId());
    String name = user.getUsername();
    Optional<String> nameOptional = roleList.stream().filter(name::equals).findFirst();
    return nameOptional.isPresent();
  }

  private List<AdjustRuleWithBLOBs> findEnable(String departmentCode) {
    AdjustRuleExample example = new AdjustRuleExample();
    example.createCriteria().andDepartmentCodeEqualTo(departmentCode).andStatusEqualTo(AdjustRuleStatusEnum.ENABLE.name());
    return adjustRuleMapper.selectByExampleWithBLOBs(example);
  }

  private List<AdjustRuleWithBLOBs> findEnableV2(String departmentCode){
    AdjustRuleDepartmentMappingExample departmentMappingExample = new AdjustRuleDepartmentMappingExample();
    departmentMappingExample.createCriteria().andDepartmentCodeEqualTo(departmentCode);
    List<AdjustRuleDepartmentMapping> departmentMappingList = departmentMappingMapper.selectByExample(departmentMappingExample);
    Checker.checkAndThrowException(CollectionUtils.isEmpty(departmentMappingList), "操作人所在部门未关联调账权限");
    List<String> ruleNoList = departmentMappingList.stream().map(AdjustRuleDepartmentMapping::getRuleNo).collect(Collectors.toList());
    AdjustRuleExample ruleExample = new AdjustRuleExample();
    ruleExample.createCriteria().andRuleNoIn(ruleNoList).andStatusEqualTo(AdjustRuleStatusEnum.ENABLE.name());
    return adjustRuleMapper.selectByExampleWithBLOBs(ruleExample);
  }

  private AdjustApproveRuleWithBLOBs findApprove(RepayReverseApproveRuleInputBo inputBo) {
    List<AdjustApproveRuleWithBLOBs> adjustRules = findApproveRule(inputBo.getDepartmentCode());
    Checker.checkArgument(CollectionUtils.size(adjustRules) <= 1, "调账审批规则配置错误");
    return CollectionUtils.isEmpty(adjustRules) ? null : adjustRules.get(0);
  }

  private List<AdjustApproveRuleWithBLOBs> findApproveRule(String departmentCode) {
    AdjustApproveRuleExample example = new AdjustApproveRuleExample();
    example.createCriteria().andDepartmentCodeEqualTo(departmentCode);
    return adjustApproveRuleMapper.selectByExampleWithBLOBs(example);
  }

  private void checkDeparmentAndOverDay(ReserveAdjustRuleReq adjustRuleReq){
    AdjustRuleExample example = new AdjustRuleExample();
    example.createCriteria().andOverdueBeginDayEqualTo(adjustRuleReq.getOverdueBeginDay())
            .andOverdueEndDayEqualTo(adjustRuleReq.getOverdueEndDay());
    List<AdjustRule> adjustRuleList = adjustRuleMapper.selectByExample(example);
    if(CollectionUtils.isEmpty(adjustRuleList)){
      return;
    }
    List<String> ruleNoList = adjustRuleList.stream().map(AdjustRule::getRuleNo).collect(Collectors.toList());
    AdjustRuleDepartmentMappingExample mappingExample = new AdjustRuleDepartmentMappingExample();
    mappingExample.createCriteria().andRuleNoIn(ruleNoList);
    List<AdjustRuleDepartmentMapping> departmentMappingList = departmentMappingMapper.selectByExample(mappingExample);

    List<String> departmentCodeList = departmentMappingList.stream().map(AdjustRuleDepartmentMapping::getDepartmentCode).collect(Collectors.toList());
    List<String> orgCode = new ArrayList<>();
    adjustRuleReq.getDepartmentCode().stream().forEach(code->{
      if(departmentCodeList.contains(code)){
        orgCode.add(code);
      }
    });
    if(CollectionUtils.isEmpty(orgCode)){
      return;
    }
    List<Org> orgList = innerssoVoFeignClientProxy.findOrgsById(orgCode);
    Checker.checkArgument(CollectionUtils.isNotEmpty(orgList), "未查到相关调账部门");
    List<String> orgNameList = orgList.stream().map(Org::getOrgName).collect(Collectors.toList());
    StringBuilder stringBuilder = new StringBuilder();
    for (String name : orgNameList) {
      stringBuilder.append(name).append(",");
    }
    stringBuilder.deleteCharAt(stringBuilder.length()-1);
    log.info("已存在调账部门：{}与逾期天数相同的规则", stringBuilder);
    throw new CjjClientException(12001, String.format("已存在调账部门：%s与逾期天数相同的规则", stringBuilder));
  }

  public void checkRuleWorkOrder(String ruleNo){
    AdjustRuleWorkOrderExample example = new AdjustRuleWorkOrderExample();
    Set<String> workOrderStatus = Constants.NOT_FINISHED_WORK_ORDER_STATUS;
    List<String> list = workOrderStatus.stream().collect(Collectors.toList());
    example.createCriteria().andCodeEqualTo(ruleNo).andStatusIn(list);
    List<AdjustRuleWorkOrder> workOrderList = adjustRuleWorkOrderMapper.selectByExample(example);
    Checker.checkArgument(CollectionUtils.isEmpty(workOrderList), "该规则未完成工单，请稍后重试");
  }

  private void existCheck(ReserveAdjustRuleReq adjustRuleReq) {
    AdjustRuleExample example = new AdjustRuleExample();
    example.createCriteria().andAdjustReasonGroupEqualTo(adjustRuleReq.getAdjustGroupName())
        .andDepartmentCodeIn(adjustRuleReq.getDepartmentCode());
    List<AdjustRuleWithBLOBs> rules = adjustRuleMapper.selectByExampleWithBLOBs(example);
    if (CollectionUtils.isEmpty(rules)) {
      return;
    }
    for (AdjustRuleWithBLOBs item : rules) {
      checkRange(item, adjustRuleReq);
    }
  }

  private void checkRange(AdjustRuleWithBLOBs item, ReserveAdjustRuleReq ruleReq) {
    Set<Integer> db = rangList(item.getOverdueBeginDay(), item.getOverdueEndDay());
    for (int i = ruleReq.getOverdueBeginDay(); i <= ruleReq.getOverdueEndDay(); i++) {
      Checker.checkArgument(!db.contains(i),
          String.format("调账组=%s部门=%s天数=%d重复", item.getAdjustReasonGroup(),
              item.getDepartmentCode(), i));
    }
  }

  private Set<Integer> rangList(int begin, int end) {
    Set<Integer> objects = Sets.newHashSet();
    for (int i = begin; i <= end; i++) {
      objects.add(i);
    }
    return objects;
  }


  private RepayReverseAdjustRuleBo convertRule(AdjustRuleWithBLOBs dbRule) {
    RepayReverseAdjustRuleBo ruleBo = JSON.parseObject(dbRule.getAdjustRule()
        , RepayReverseAdjustRuleBo.class);
    ruleBo.setRuleNo(dbRule.getRuleNo());
    ruleBo.setAdjustReasonGroup(dbRule.getAdjustReasonGroup());
    ruleBo.setStatus(dbRule.getStatus());
    ruleBo.setOverdueBeginDay(dbRule.getOverdueBeginDay());
    ruleBo.setOverdueEndDay(dbRule.getOverdueEndDay());
    ruleBo.setUpdatedBy(dbRule.getUpdateBy());
    ruleBo.setUpdateAt(dbRule.getUpdatedAt());
    ruleBo.setRuleName(dbRule.getRuleName());
    List<AdjustRuleDepartmentMapping> ruleDepartmentMapping = adjustConfigProxy.findRuleDepartmentMapping(dbRule.getRuleNo(), null);
    if(CollectionUtils.isNotEmpty(ruleDepartmentMapping)){
      List<String> departmentCodeList = ruleDepartmentMapping.stream().map(AdjustRuleDepartmentMapping::getDepartmentCode).collect(Collectors.toList());
      List<Org> orgList = innerssoVoFeignClientProxy.findOrgsById(departmentCodeList);
      Checker.checkArgument(CollectionUtils.isNotEmpty(orgList), "部门不存在");
      List<DepartmentBo> departmentList = new ArrayList<>();
      for(Org org : orgList){
        DepartmentBo departmentBo = new DepartmentBo();
        departmentBo.setDepartmentName(org.getOrgName());
        departmentBo.setDepartmentCode(org.getOrgId());
        departmentList.add(departmentBo);
      }
      ruleBo.setDepartmentList(departmentList);
    }
    return ruleBo;
  }


  public void saveApproveRule(RepayReverseApproveRuleBo ruleBo) {
    Checker.checkArgument(ruleBo.getDepartmentName() != null,"部门不存在");
    Checker.checkArgument(CollectionUtils.isNotEmpty(ruleBo.getApproveRuleItemBos()),"审批规则是空");
    Org org = innerssoVoFeignClientProxy.findByOrgName(ruleBo.getDepartmentName());
    Checker.checkArgument(org != null,"部门不存在");
    AdjustApproveRuleWithBLOBs rule = new AdjustApproveRuleWithBLOBs();
    rule.setApproveRuleNo(IDUtils.genUUID());
    rule.setDepartmentCode(org.getOrgId());
    rule.setDepartmentName(org.getOrgName());
    rule.setApproveRule(JSON.toJSONString(ruleBo));
    rule.setUpdateBy(Constants.SYSTEM);
    rule.setCreatedBy(Constants.SYSTEM);
    rule.setUpdatedAt(new Date());
    rule.setCreatedAt(new Date());
    adjustApproveRuleMapper.insertSelective(rule);
  }

  public List<CodeName> getOrgV2(){
    List<CodeName> codeNameList = new ArrayList<>();
    AdjustRuleDepartmentMappingExample example = new AdjustRuleDepartmentMappingExample();
    List<AdjustRuleDepartmentMapping> departmentMappingList = departmentMappingMapper.selectByExample(example);
    List<String> code = departmentMappingList.stream().map(AdjustRuleDepartmentMapping::getDepartmentCode).collect(Collectors.toList());
    List<Org> orgList = innerssoVoFeignClientProxy.findOrgsById(code);
    List<Org> enableList = orgList.stream().filter(org -> !org.getStatus().equals(Constants.ORG_DISABLE_STATUS)).collect(Collectors.toList());
    for (Org org : enableList) {
      CodeName codeName = new CodeName();
      codeName.setCode(org.getOrgId());
      codeName.setName(org.getOrgName());
      codeNameList.add(codeName);
    }
    codeNameList = codeNameList.stream().distinct().collect(Collectors.toList());
    return codeNameList;
  }

  public void checkExistRuleName(String ruleName){
    AdjustRuleExample example = new AdjustRuleExample();
    example.createCriteria().andRuleNameEqualTo(ruleName);
    List<AdjustRule> ruleList = adjustRuleMapper.selectByExample(example);
    Checker.checkArgument(CollectionUtils.isEmpty(ruleList), "调账规则名称已存在");
  }

  public TreeNode getDepartmentTree(){
    List<Org> allOrgs = innerssoVoFeignClientProxy.getAllOrgs();
    List<TreeNode> pool = allOrgs.stream().filter(org -> !org.getStatus().equals(Constants.ORG_DISABLE_STATUS)).map(Org::toTreeNode).collect(Collectors.toList());
    TreeNode node = TreeNode.fromPool(pool);
    node.authorize(node.getChildren().get(0).getId(), "true");
    TreeNode root = node == null ? new TreeNode() : node.getChildren().get(0);
    return root;
  }

  public String uploadFile(MultipartFile multipartFile) {
    String originalFilename = multipartFile.getOriginalFilename();
    String timeStr = DateTransUtil.localDateTimeToString(DateTransUtil.dateToLocalDateTime(new Date()), "yyyyMMddhhmmssSSS");
    String id = timeStr + "_" + originalFilename;
    fileUploadService.upload(id, FOLDER_NAME, multipartFile);
    return FOLDER_NAME + "/" + id;
  }

}


