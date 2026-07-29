package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.CommonGrayUtil;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.CustomerInfoListReq;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户信息代理类
 * @author xiayu
 */
@Service
@Slf4j
public class PersonasFeignClientProxy {
  @Autowired
  @Setter
  private PersonasFeignClient personasFeignClient;

  @Autowired
  private CustomerFeignClientProxy customerFeignClientProxy;

  @Autowired
  private Configs configs;

  /**
   * 获取用户信息
   * @param req req
   * @return UserApplyInfoResp
   */
  public List<UserApplyInfoResp> getUserApplyInfo(UserApplyInfoReq req) {
    boolean switchOpen = getCustomerSdkChangeSwitchConfigBo(req.getUid());
    if (switchOpen) {
      return customerFeignClientProxy.getUserApplyInfo(req);
    } else {
      return personasFeignClient.getUserApplyInfo(req);
    }
  }

  /**
   * 获取用户信息列表
   * @param customerInfoListReq req
   * @return UserApplyInfoResp
   */
  public List<CustomerInfoRes> queryCustomerInfoList(CustomerInfoListReq customerInfoListReq) {
    boolean switchOpen = getCustomerSdkChangeSwitchConfigBo(null);
    if (switchOpen) {
      return customerFeignClientProxy.queryCustomerInfoList(customerInfoListReq);
    } else {
      return personasFeignClient.queryCustomerInfoList(customerInfoListReq);
    }
  }

  /**
   * 获取用户信息
   * @param infoReq req
   * @return CustomerInfoRes
   */
  public CustomerInfoRes queryCustomerInfo(CustomerInfoReq infoReq) {
    boolean switchOpen = getCustomerSdkChangeSwitchConfigBo(infoReq.getUid());
    if (switchOpen) {
      return customerFeignClientProxy.queryCustomerInfo(infoReq);
    } else {
      return personasFeignClient.queryCustomerInfo(infoReq);

    }
  }
  public UserApplyInfoResp findPersonas(String uid) {
    UserApplyInfoReq req = UserApplyInfoReq.builder()
        .uid(uid)
        .build();
    List<UserApplyInfoResp> userApplyInfoResps = getUserApplyInfo(req);
    if (CollectionUtils.isEmpty(userApplyInfoResps)) {
      throw new CjjClientException(12001, "根据uid获取不到用户信息");
    }
    return userApplyInfoResps.get(0);
  }

  public UserApplyInfoResp findPersonasInfo(String uid) {
    UserApplyInfoReq req = UserApplyInfoReq.builder()
            .uid(uid)
            .build();
    List<UserApplyInfoResp> userApplyInfoResps = getUserApplyInfo(req);
    if (CollectionUtils.isEmpty(userApplyInfoResps)) {
      return null;
    }
    return userApplyInfoResps.get(0);
  }

  public UserApplyInfoResp findPersonasByMobile(String mobile) {
    UserApplyInfoReq req = UserApplyInfoReq.builder()
        .mobile(mobile)
        .build();
    List<UserApplyInfoResp> userApplyInfoResps = getUserApplyInfo(req);
    if (CollectionUtils.isEmpty(userApplyInfoResps)) {
      throw new CjjClientException(12001, "根据mobile获取不到用户信息");
    }
    return userApplyInfoResps.get(0);
  }

  public CustomerInfoRes find(OrderInfoQueryByUserReq req) {
    CustomerInfoListReq customerInfoListReq = new CustomerInfoListReq();
    customerInfoListReq.setCustomerNos(StringUtils.isNotBlank(req.getCustomerNo()) ? Collections.singletonList(req.getCustomerNo()) : null);
    customerInfoListReq.setMobiles(StringUtils.isNotBlank(req.getPhoneNum()) ? Collections.singletonList(req.getPhoneNum()) : null);
    customerInfoListReq.setUids(StringUtils.isNotBlank(req.getUid()) ? Collections.singletonList(req.getUid()) : null);
    List<CustomerInfoRes> customerInfoResList = queryCustomerInfoList(customerInfoListReq);
    Checker.checkAndThrowException(CollectionUtils.isEmpty(customerInfoResList), "获取不到用户信息");
    if (customerInfoResList.size() == 1) {
      return customerInfoResList.get(0);
    }
    List<CustomerInfoRes> filterCustomer = customerInfoResList.stream().filter(c -> !c.getUid().startsWith("jxd-")).collect(Collectors.toList());
    if (CollectionUtils.isNotEmpty(filterCustomer)) {
      return filterCustomer.get(0);
    }
    return customerInfoResList.get(0);
  }

  public List<CustomerInfoRes> findCustomers(List<String> uids, List<String> mobiles, List<String> customerNos){
    CustomerInfoListReq customerInfoListReq = new CustomerInfoListReq();
    customerInfoListReq.setUids(CollectionUtils.isNotEmpty(uids) ? uids : null);
    customerInfoListReq.setMobiles(CollectionUtils.isNotEmpty(mobiles) ? mobiles : null);
    customerInfoListReq.setCustomerNos(CollectionUtils.isNotEmpty(customerNos) ? customerNos : null);

    List<CustomerInfoRes> customerInfoResList = queryCustomerInfoList(customerInfoListReq);
    return customerInfoResList.stream().filter(c -> !c.getUid().startsWith("jxd-")).collect(Collectors.toList());
  }

  public CustomerInfoRes findCustomer(String uid){
    OrderInfoQueryByUserReq userReq = new OrderInfoQueryByUserReq();
    userReq.setUid(uid);
    return find(userReq);
  }

  public CustomerInfoRes findCustomer(String uid, boolean allStatus) {
    CustomerInfoReq infoReq = new CustomerInfoReq();
    infoReq.setUid(uid);
    infoReq.setQueryAllStatus(allStatus);
    CustomerInfoRes customerInfoRes = queryCustomerInfo(infoReq);
    Checker.checkAndThrowException(customerInfoRes == null, "获取不到用户信息");
    return customerInfoRes;
  }

  public CustomerInfoRes findCustomerByCustomerNo(String customerNo){
    OrderInfoQueryByUserReq userReq = new OrderInfoQueryByUserReq();
    userReq.setCustomerNo(customerNo);
    return find(userReq);
  }

  public CustomerInfoRes getCustomerInfoRes(String uid, String customerNo) {
    OrderInfoQueryByUserReq req = new OrderInfoQueryByUserReq();
    req.setUid(uid);
    req.setCustomerNo(customerNo);
    return findCustomer(req);
  }


  public CustomerInfoRes findCustomer(OrderInfoQueryByUserReq req) {
    CustomerInfoListReq customerInfoListReq = new CustomerInfoListReq();
    customerInfoListReq.setCustomerNos(StringUtils.isNotBlank(req.getCustomerNo()) ? Collections.singletonList(req.getCustomerNo()) : null);
    customerInfoListReq.setMobiles(StringUtils.isNotBlank(req.getPhoneNum()) ? Collections.singletonList(req.getPhoneNum()) : null);
    customerInfoListReq.setUids(StringUtils.isNotBlank(req.getUid()) ? Collections.singletonList(req.getUid()) : null);
    List<CustomerInfoRes> customerInfoResList = queryCustomerInfoList(customerInfoListReq);
    if(CollectionUtils.isEmpty(customerInfoResList)){
      return null;
    }
    if (customerInfoResList.size() == 1) {
      return customerInfoResList.get(0);
    }
    List<CustomerInfoRes> filterCustomer = customerInfoResList.stream().filter(c -> !c.getUid().startsWith("jxd-")).collect(Collectors.toList());
    if (CollectionUtils.isNotEmpty(filterCustomer)) {
      return filterCustomer.get(0);
    }
    return customerInfoResList.get(0);
  }

  public CustomerInfoRes getCustomerInfoRes(String uid, String phone, String customerNo){
    OrderInfoQueryByUserReq req = new OrderInfoQueryByUserReq();
    req.setUid(uid);
    req.setPhoneNum(phone);
    req.setCustomerNo(customerNo);
    return find(req);
  }

  /**
   * 根据客户号查用户信息
   * @param customerNo
   * @return
   */
  public String getUidByCustomNo(String customerNo) {
    CustomerInfoReq customerInfoReq = new CustomerInfoReq();
    customerInfoReq.setCustomerNo(customerNo);
    customerInfoReq.setQueryAllStatus(true);
    try {
      CustomerInfoRes customerInfoRes = queryCustomerInfo(customerInfoReq);

      if (customerInfoRes == null) {
        throw new CjjClientException(1001, "客户号对应的用户信息不存在");
      }
      return customerInfoRes.getUid();
    } catch (Exception e) {
      log.warn("查询用户uid发生错误", e);
      return "";
    }
  }

  /**
   * 重新试算校验调账金额是否是否灰度
   * @param uid uid
   * @return boolean
   */
  public boolean getCustomerSdkChangeSwitchConfigBo(String uid) {
    // 获取灰度配置
    CommonGraySwitchConfigBo configBo = configs.getCustomerPersonSdkChangeSwitchConfigBo();
    // 判断是否在灰度内
    return CommonGrayUtil.inGray(configBo, uid);
  }
}
