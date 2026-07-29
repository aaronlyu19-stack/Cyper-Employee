package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayPlanBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 通用处理二清查询还款计划
 **/
@Slf4j
@Service
public class CommonClearingFetchRepayPlanHandler extends AbstractClearingFetchRepayPlanHandler {

    @Autowired
    private IObtainDataService obtainDataService;

    @Override
    protected void buildParam(ClearingRepayPlanBo repayPlanBo, ClearingQueryAssetPlanContext context) {
        StageOrder stageOrder = context.getStageOrder();
        String bank = repayPlanBo.getBank();
        Map dataJson = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
        dataJson = Optional.ofNullable(dataJson).orElse(new HashMap());
        if (BankEnum.ZBANK.name().equals(bank)) {
            dataJson.put(GwParamKeyConstant.REQUEST_NO, sequenceUtil.getSeqNo(bank, BizSupportEnum.REPAY_PLAN));
        }
        dataJson.put(GwParamKeyConstant.ID_CARD_NO, repayPlanBo.getIdNo());
        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
        dataJson.put(GwParamKeyConstant.CREDIT_NO, repayPlanBo.getCreditNo());
        dataJson.put(GwParamKeyConstant.CREDIT_INFO, repayPlanBo.getCreditInfo());
        dataJson.put(GwParamKeyConstant.APPLY_NO, stageOrder.getTransSerial());

        Map quotaMap = obtainData(context);
        if (!CollectionUtils.isEmpty(quotaMap)) {
            dataJson.put(GwParamKeyConstant.DATA_JSON, quotaMap);
        }

        repayPlanBo.setDataJson(dataJson);

    }

    protected Map  obtainData(ClearingQueryAssetPlanContext context) {
        try {
            StageOrder stageOrder = context.getStageOrder();
            String bank = context.getBank();
            String uid = stageOrder.getUid();
            LendTransBo lendTransBo = new LendTransBo();
            LendForm lendForm = new LendForm();
            BeanUtils.copyProperties(stageOrder, lendForm);
            lendForm.setBank(stageOrder.getFund());
            lendForm.setDebitCardNo(stageOrder.getLendCardNo());
            lendForm.setCreditCardNo(stageOrder.getLendCardNo());
            lendForm.setUid(uid);
            lendTransBo.setLendForm(lendForm);
            lendTransBo.setBank(lendForm.getBank());

            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            params.put("cardNo", stageOrder.getLendCardNo());
            params.put("creditCardNo", lendForm.getCreditCardNo());

            JSONObject obtainDataJson = obtainDataService.obtainData(bank, ObtainTypeEnum.QUOTA, params);
            JSONObject selfJson = obtainDataService.obtainDate(bank, ObtainTypeEnum.QUOTA, lendTransBo);
            if (obtainDataJson == null) {
                return selfJson;
            }
            if (selfJson == null) {
                return obtainDataJson;
            }
            obtainDataJson.putAll(selfJson);
            return obtainDataJson;
        } catch (Exception e) {
            log.warn("二清还款计划获取，取数异常,{}", JSON.toJSONString(context),e);
            return null;
        }
    }

    @Override
    public List<String> supportBanks() {
        return Arrays.asList(ClearingFetchRepayPlanService.COMMON);
    }
}
