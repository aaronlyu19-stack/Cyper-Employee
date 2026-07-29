package cn.caijiajia.accountingoperation.offline.reserve;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.*;
import cn.caijiajia.accountingoperation.common.req.repayreserve.*;
import cn.caijiajia.accountingoperation.constant.AdjustReasonStatusEnum;
import cn.caijiajia.accountingoperation.constant.AdjustRuleStatusEnum;
import cn.caijiajia.accountingoperation.controller.AccountAdjustConfigController;
import cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustRuleService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.innersso.feignclient.InnerssoVoFeignClient;
import cn.caijiajia.innersso.vo.Org;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@Ignore
public class AccountAdjustRuleControllerTest extends BaseTest {

  @Autowired
  private AccountAdjustConfigController ruleController;
  @Autowired
  private InnerssoVoFeignClientProxy feignClientProxy;
  @Mock
  private InnerssoVoFeignClient mockSso;
  @Autowired
  private AdjustRuleService ruleService;

  @Test
  public void saveAdjustReason() {
    ParameterThreadLocal.setUid(YYZ);
    ParameterThreadLocal.setName("test");
    reasons.forEach(it -> {
      ReserveReasonReq req = new ReserveReasonReq();
      req.setAdjustReasonName(it);
      req.setStatus(AdjustReasonStatusEnum.ENABLE.name());
      ruleController.saveAdjustReason(req);
    });
    List<RepayReverseAdjustReasonBo> reasonBoList = ruleController.queryAdjustReason(new ReserveReasonGetReq());
    Assert.assertTrue(CollectionUtils.isNotEmpty(reasonBoList));

    saveAdjustGroup();
  }

  private void saveAdjustGroup() {
    ParameterThreadLocal.setUid(YYZ);
    ParameterThreadLocal.setName("test");
    groups.forEach(it -> {
      ReserveReasonGroupReq req = new ReserveReasonGroupReq();
      req.setAdjustGroupName(it);
      req.setAdjustReasonNames(reasons);
      ruleController.saveAdjustReasonGroup(req);
    });
    List<RepayReverseAdjustReasonGroupBo> groupBos = ruleController.queryAdjustGroup(new ReserveReasonGroupGetReq());
    Assert.assertTrue(CollectionUtils.isNotEmpty(groupBos));
  }

  @Test
  public void saveAdjustRule() {
    try {
      //mock部门
      mockShowOrg();
      ParameterThreadLocal.setUid(YYZ);
      ParameterThreadLocal.setName("test");
      ReserveAdjustRuleReq ruleReq = new ReserveAdjustRuleReq();
      ruleReq.setAdjustGroupName(groups.get(0));
      ruleReq.setDepartmentCode(Lists.newArrayList(YYZ_ORG));
      ruleReq.setOverdueBeginDay(1);
      ruleReq.setOverdueEndDay(10);
      ruleReq.setM0Rules(Lists.newArrayList(build(ComponentsEnum.WARRANTY_FEE, 100)));
      ruleReq.setOtherRules(Lists.newArrayList(build(ComponentsEnum.INTEREST, 100),build(ComponentsEnum.INTEREST, 100),
          build(ComponentsEnum.WARRANTY_FEE, 100)));
      ruleController.createAdjustRule(ruleReq);
    }catch (Exception ex){
      ex.printStackTrace();
    }
    try {
      //mock部门
      mockShowOrg();
      ReserveAdjustRuleReq ruleReq = new ReserveAdjustRuleReq();
      ruleReq.setAdjustGroupName(groups.get(0));
      ruleReq.setDepartmentCode(Lists.newArrayList(YYZ_ORG));
      ruleReq.setOverdueBeginDay(11);
      ruleReq.setOverdueEndDay(9999);
      ruleReq.setM0Rules(Lists.newArrayList(build(ComponentsEnum.WARRANTY_FEE, 50)));
      ruleReq.setOtherRules(Lists.newArrayList(build(ComponentsEnum.INTEREST, 100),
          build(ComponentsEnum.WARRANTY_FEE, 50)));
      ruleController.createAdjustRule(ruleReq);
    }catch (Exception ex){
      ex.printStackTrace();
    }

    ReserveAdjustRuleQueryReq queryReq = new ReserveAdjustRuleQueryReq();
    queryReq.setStatus(AdjustRuleStatusEnum.ENABLE.name());
    queryReq.setAdjustGroupName(groups.get(0));
    queryReq.setDepartmentCode(Lists.newArrayList(YYZ_ORG));
    List<RepayReverseAdjustRuleBo> results = ruleController.queryAdjustRule(queryReq);
    Assert.assertTrue(CollectionUtils.isNotEmpty(results));

    ReserveAdjustRuleStatusUpdateReq updateReq = new ReserveAdjustRuleStatusUpdateReq();
    updateReq.setRuleNo(results.get(0).getRuleNo());
    updateReq.setStatus(AdjustRuleStatusEnum.ENABLE.name());
    ruleController.updateAdjustRuleStatus(updateReq);
  }


  private ReserveAdjustRuleComponentReq build(ComponentsEnum componentsEnum, int percent) {
    return new ReserveAdjustRuleComponentReq(componentsEnum, percent);
  }

  public void mockShowOrg(){
    Org org = new Org();
    org.setOrgId(YYZ_ORG);
    org.setOrgName("交易账户");
    when(mockSso.showOrg(any()))
        .thenReturn(org);
    feignClientProxy.setInnerssoVoFeignClient(mockSso);
  }

  //@Test
  public void saveApproveRule() {
    RepayReverseApproveRuleBo ruleBo = build("委外督导一组","wc");
    ruleService.saveApproveRule(ruleBo);
    ruleBo = build("上海催收组","nc");
    ruleService.saveApproveRule(ruleBo);
  }

  public RepayReverseApproveRuleBo build(String name,String prefix){
    RepayReverseApproveRuleBo approveRuleBo = new RepayReverseApproveRuleBo();
    approveRuleBo.setDepartmentName(name);
    approveRuleBo.setApproveRuleItemBos(Lists.newArrayList());
    approveRuleBo.getApproveRuleItemBos().add(buildItem(0,200,prefix+"_0_200"));
    approveRuleBo.getApproveRuleItemBos().add(buildItem(201,2000,prefix+"_201_2000"));
    approveRuleBo.getApproveRuleItemBos().add(buildItem(2001,5000,prefix+"_2001_5000"));
    approveRuleBo.getApproveRuleItemBos().add(buildItem(5001,99999999,prefix+"_5001_99999999"));
    return approveRuleBo;
  }

  private RepayReverseApproveRuleItemBo buildItem(int min,int max,String code){
    RepayReverseApproveRuleItemBo itemBo = new RepayReverseApproveRuleItemBo();
    itemBo.setMinAdjustAmt(min);
    itemBo.setMaxAdjustAmt(max);
    itemBo.setApproveCode(code);
    return itemBo;
  }


}
