package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.common.req.UserLimitReq;
import cn.caijiajia.hbloandeal.common.resp.PersonalCashLimitJumpUrlResp;
import cn.caijiajia.hbloandeal.common.resp.PreLoanInProcessResp;
import cn.caijiajia.hbloandeal.common.resp.PreLoanInfoResp;
import cn.caijiajia.hbloandeal.common.resp.UserStatusResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.service.PendingLendRequestService;
import cn.caijiajia.hbloandeal.service.impl.PersonalInformationService;
import cn.caijiajia.hbloandeal.service.legacy.LegacyPreLoanService;
import cn.caijiajia.hbloandeal.service.mainpage.UserLimitHandler;
import cn.caijiajia.hbloandeal.service.mainpage.UserStatusHandler;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.lendengine.feignclient.LendEnginePreLoanFeignClient;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author shehong
 * @date 2019/10/18
 */
@RestController
public class HbLoanDealController {

    @Autowired
    private UserLimitHandler userLimitHandler;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;

    @Autowired
    private LegacyPreLoanService legacyPreLoanService;

    @Autowired
    private UserStatusHandler userStatusHandler;

    @Autowired
    private PersonalInformationService personalInformationService;

    @Autowired
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Autowired
    private LendEnginePreLoanFeignClient lendEnginePreLoanFeignClient;

    @Autowired
    private Configs configs;


    /**
     * 获取用户额度
     *
     * @return
     */
    @RequestMapping(value = "/getUserLimit", method = RequestMethod.POST)
    public Map<String,BizTypeLimit> getUserLimit(@RequestBody UserLimitReq userLimitReq) {
        String uid = userLimitReq.getUid();
        if(StringUtils.isEmpty(uid)){
            uid = ParameterThreadLocal.getUid();
        }
        LimitDetailResp limitDetailResp = userLimitHandler.getUserLimit(uid);
        Map<String, BizTypeLimit> bizTypeLimitMap = limitDetailResp.getBizTypeLimitMap();
        if (MapUtils.isEmpty(bizTypeLimitMap) || CollectionUtils.isEmpty(userLimitReq.getBussinessTypes())) {
            return bizTypeLimitMap;
        }
        Map<String,BizTypeLimit> limitMap = Maps.newHashMap();
        for (Map.Entry<String, BizTypeLimit> bizTypeLimitEntry : bizTypeLimitMap.entrySet()) {
            if (userLimitReq.getBussinessTypes().contains(bizTypeLimitEntry.getKey()) &&  bizTypeLimitEntry.getValue()!= null){
                limitMap.put(bizTypeLimitEntry.getKey(), bizTypeLimitEntry.getValue());
            }
        }
        return limitMap;
    }

    /**
     * 判断用户是否有预借款记录（true:有记录，false:无记录）
     *
     * @return
     */
    @RequestMapping(value = "/hasPreLoanRecords", method = RequestMethod.GET)
    public boolean hasPreLoanRecords(@RequestParam("uid") String uid) {
        // 预借款数据迁移
        PreLoanInfoResp preLoanInfoResp = JSON.parseObject(JSON.toJSONString(lendEngineRouteFeignClient.queryPreLoanInfo(uid)), PreLoanInfoResp.class);
        return CollectionUtils.isNotEmpty(preLoanInfoResp.getPreLoanInfoList());
    }

    /**
     * 获取用户的审核状态
     *
     * @return
     */
    @RequestMapping(value = "/getUserStatus", method = RequestMethod.GET)
    public UserStatusResp getUserStatus(@RequestParam("uid") String uid, @RequestParam("showDsEntry") boolean showDsEntry) {
        UserStatusResp resp = new UserStatusResp();
        UserStatusBo userStatusBo = userStatusHandler.getUserStatus(uid,showDsEntry);
        BeanUtils.copyProperties(userStatusBo,resp);
        return resp;
    }

    /**
     * 个人信息精简-获取重资产CASH额度相关跳转链接
     *
     * @return
     */
    @RequestMapping(value = "/getCashLimitJumpUrl", method = RequestMethod.GET)
    public PersonalCashLimitJumpUrlResp getCashLimitJumpUrl() {
        String uid = ParameterThreadLocal.getUid();
       return personalInformationService.queryCashLimitJumpUrl(uid);
    }

    /**
     * 查询是否有进行中的预借款流水
     *
     * @return true:有进行中的流水，false:无进行中的流水
     */
    @ApiOperation("查询是否有进行中的预借款流水")
    @GetMapping(value = "/hasPreLoanRecordsInProcess")
    public PreLoanInProcessResp hasPreLoanRecordsInProcess() {
        String uid = ParameterThreadLocal.getUid();
        //额度重审后预借款需求，灰度关闭时返回false,则前端处不会显示按钮
        if(configs.getLimitReviewPreloanGrayConfig() == 0){
            return PreLoanInProcessResp.builder().preLoanInProcessExist(true).build();
        }
        Boolean preLoanInProcessExist = lendEnginePreLoanFeignClient.hasPreLoanRecordsInProcess(uid);
        return PreLoanInProcessResp.builder().preLoanInProcessExist(preLoanInProcessExist).build();
    }
}
