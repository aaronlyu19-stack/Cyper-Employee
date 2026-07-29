package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.zbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 众邦委托担保合同
 *
 * @Author wangjingyuan
 * @Date 2019-07-31 14:08
 * @Version 1.0
 **/
@Slf4j
@Service
public class ZbankWtdbhtService implements IESignMsgSendService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(order.getUid());
        // 获取保单费用
//        Map<String, String> map = new HashMap<>();
//        map.put("uid", lendForm.getUid());
//        map.put("orderNo", lendForm.getStageOrderNo());
//        map.put("includePlan", "true");
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        Integer warrantyFee = 0;
//        if (null != loanOrdersInfo
//                && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())
//                && loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())) {
//            warrantyFee = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
//        } else {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "保费获取失败");
//        }
        Integer  warrantyFee = resourceMappingTool.getWarrantyFeeNew(lendTransBo.getLendForm().getUid(),lendTransBo.getLendForm().getStageOrderNo());
        List<StagePlan> plans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        Optional<Date> loanEndDate = plans.stream().filter(plan -> plan.getStageNo().equals(order.getTotalStage())).map(StagePlan::getRepayDate).findFirst();
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(order.getStageOrderNo())
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false").build();
        Map<String, Object> params = Maps.newHashMap();
        params.put("contractNoNew", stageOrderNo);
        params.put("userName", resp.getName());
        params.put("userIdNo", resp.getIdentificationNo());
        params.put("principle", MoneyUtil.fen2Yuan(order.getAmount()).toString());
        params.put("loanStartDate", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        params.put("loanEndDate", loanEndDate.isPresent() ? DateUtils.dateToString(loanEndDate.get(), DateStyle.YYYY_MM_DD_CN) : "");
        params.put("signDay", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_CN));
        params.put("repayAmount", new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP).toString());
        params.put("stage", Integer.toString(order.getTotalStage()));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
