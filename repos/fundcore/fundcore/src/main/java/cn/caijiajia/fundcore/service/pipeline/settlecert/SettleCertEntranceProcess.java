package cn.caijiajia.fundcore.service.pipeline.settlecert;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertGwTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ApplyTypeEnum;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.settlecert.DefaultSettleCertService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 结清证明入口
 */
@Slf4j
@Component
public class SettleCertEntranceProcess extends AutoNameProcess<SettleCertGwTransBo> {

    @Autowired
    private DefaultSettleCertService defaultSettleCertService;
    @Autowired
    private ObtainUserInfoService userInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<SettleCertGwTransBo> context, SettleCertGwTransBo bo) {
        log.info("SettleCertEntranceProcess-transBo=,{}", JSONObject.toJSON(bo));
        if(Optional.ofNullable(bo.getStatusType()).isPresent()){
            return next();
        } else{
            StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(bo.getOrderNo());
            UserApplyInfoResp userInfo = userInfoService.getUserInfo(order.getUid());
            bo.setUid(order.getUid());
            bo.getData().put(GwParamKeyConstant.ORDER_NO,order.getStageOrderNo());
            bo.getData().put(GwParamKeyConstant.LOAN_NO, order.getLoanReceiptNo());
            bo.getData().put(GwParamKeyConstant.STAGE_ORDER, order);
            bo.getData().put(GwParamKeyConstant.USER_INFO, userInfo);
            bo.getData().put(GwParamKeyConstant.APPLY_NO, sequenceUtil.getSeqNo(bo.getBank(), BizSupportEnum.SETTLE_CERT_APPLY));

            Map<String, List<String>> bankBizDecision = configs.getBankBizDecision();
            if (CollectionUtils.isNotEmpty(bankBizDecision.get(bo.getBank()))){
                bankBizDecision.get(bo.getBank())
                        .forEach(decision -> {
                            Map<String, Object> facts= context.getFacts();
                            if (MapUtils.isEmpty(facts)){
                                facts = new HashMap<>();
                            }
                            facts.put(decision, YesNoEnum.YES);
                        });
            }
            SettleCert settleCert = defaultSettleCertService.initSettleCert(bo, order);
            bo.getData().put(GwParamKeyConstant.APPLY_DATE,DateUtils.dateToString(settleCert.getApplyTime(), DateStyle.YYYY_MM_DD));
            return next();
        }

    }
}
