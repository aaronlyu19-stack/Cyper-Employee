package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.ygxjcfc.builder;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 阳光自动扣款协议
 * Created by huangshimin on 2021-05-13.
 */
@Slf4j
@Service
@ESignTemplateCode(value = "YGXJCFC.zdhkxy")
public class YgxjcfcZdhkxyBuilder extends YgxjcfcBaseBuilder {

    @Autowired
    private StageOrderService stageOrderService;
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo, Map<String, Object> exts) {
        List<String> resourceNames = Lists.newArrayList(
                "userName",
                "userIdNo",
                "repayCardName",
                "repayCardNo"
        );
        Map<String, Object> commonResources = getCommonResources(lendTransBo, resourceNames);
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
        commonResources.put("signDay", DateUtils.dateToString(order != null && order.getBizDate() !=null ? order.getBizDate() : new Date(), DateStyle.YYYY_MM_DD_CN));

        return commonResources;
    }
}
