package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.jmx;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FeeToMaxUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * @Description: 金美信消金-委托保证合同	jmx_wtbzht
 * @Author: zhanghua
 * @CreateDate: 2019-08-07 19:31
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-08-07 19:31
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
public class JmxWtbzhtESignService implements IESignMsgSendService {


    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private Configs configs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private ResourceMappingTool resourceMappingTool;
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        List<String> stageOrders = eSignConfigs.getEsignStageOrder().getOrDefault(lendForm.getBank(), null);
        String repair = "false";
        if (CollectionUtils.isNotEmpty(stageOrders) && stageOrders.contains(stageOrderNo)) {
            repair = "true";
        }
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        Integer warranty = 0;
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair(repair).build();
//        Map<String, String> map = new HashMap<>();
//        map.put("uid", lendForm.getUid());
//        map.put("orderNo", lendForm.getStageOrderNo());
//        map.put("includePlan", "true");
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        if (loanOrdersInfo == null || CollectionUtils.isEmpty(loanOrdersInfo.getOrdersInfoList())) {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
//        }
//        warranty = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
        warranty = resourceMappingTool.getWarrantyFeeNew(lendForm.getUid(), lendForm.getStageOrderNo());
        log.info("金美信信托担保费：{}", warranty);

//        List<OrdersInfo.PlanInfo> planInfoList = loanOrdersInfo.getOrdersInfoList().get(0).getPlanInfoList();
//        planInfoList.sort(Comparator.comparing(OrdersInfo.PlanInfo::getStagePlanNo));
        Date loanEndDate = resourceMappingTool.getLoanEndDate(lendForm.getUid(), lendForm.getStageOrderNo());
        log.info("金美信信托合同终止日期：{}", loanEndDate);
        BigDecimal amount = new BigDecimal(order.getAmount())
                .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);
        BigDecimal warrantyAmt = new BigDecimal(warranty)
                .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);

        Map<String, Object> params = Maps.newHashMap();
        params.put("orderNo", lendForm.getStageOrderNo());
        params.put("signDay", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        params.put("userName", userInfo.getName());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("contactAddr", userInfo.getIdentAddress());
        params.put("capitalPrinciple", FeeToMaxUtils.change(amount.doubleValue()));//FeeToMaxUtils.change(amount.doubleValue())
        params.put("principle", amount);
        params.put("loanStartDate", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        params.put("loanEndDate", DateUtils.dateToString(loanEndDate, DateStyle.YYYY_MM_DD_CN));
        params.put("stage", order.getTotalStage());
        params.put("shuhefuwufeiall", warrantyAmt);//获取核心的担保费
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
