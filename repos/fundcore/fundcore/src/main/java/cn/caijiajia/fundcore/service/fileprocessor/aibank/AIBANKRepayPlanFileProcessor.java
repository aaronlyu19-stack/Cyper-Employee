package cn.caijiajia.fundcore.service.fileprocessor.aibank;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fileprocessor.FileProcessContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fileprocessor.RepayPlanFileProcessor;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 百信还款计划文件处理器
 * 资方无法区别是中世普惠担保公司 还是 原联创担保公司
 * 只能根据资方给的文件 反解析出对应的担保公司标识 传给上游
 *
 *
 * @author huchen
 * @date 2025/06/20
 */
@Component
@Order(1)
@Slf4j
public class AIBANKRepayPlanFileProcessor extends RepayPlanFileProcessor {

    private static final String FIELD_KEY = "guaranteeCompany";
    private static final String MASTER_COMPANY = "masterGuaranteeCompany";
    private static final String UNION_COMPANY = "unionGuaranteeCompany";

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected StringBuilder buildBo(FileProcessContext context, String line) {
        List<String> dataList = split(line, PARTITION);
        return buildDtsData(context, dataList);
    }

    /**
     * 构建目标数据
     *
     * @param context 上下文
     * @param dataList 数据列表
     * @return {@link StringBuilder }
     */
    @Override
    protected StringBuilder buildDtsData(FileProcessContext context, List<String> dataList) {
        List<String> heads = context.getHeads();
        JSONObject parseJsonObject = parseJsonObject(heads, dataList);
        StageOrder stageOrder = matchStageOrder(parseJsonObject);
        StageOrder stageOrderWithBlobs = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrder.getStageOrderNo());
        JSONObject dataJson = toJson(stageOrder);
        RepayPlanItemBo repayPlanItemBo = matchRepayPlan(parseJsonObject, stageOrder);
        dataJson.putAll(toJson(repayPlanItemBo));
        StringBuilder builder = new StringBuilder();
        heads.forEach(filed -> {
            Object fieldValue =  parseJsonObject.get(filed);
            Object stageOrderValue =  dataJson.get(filed);
            JSONObject extend = JSON.parseObject(stageOrderWithBlobs.getExtend());
            // 百信银行 主担保公司名称 从订单表中取担保公司值
            if (FIELD_KEY.equals(filed) && extend.containsKey(MASTER_COMPANY) && extend.containsKey(UNION_COMPANY)
                    && !Objects.equals(extend.getString(UNION_COMPANY), fieldValue)) {
                fieldValue = extend.getString(MASTER_COMPANY);
            }
            builder.append(nvl(fieldValue, stageOrderValue));
            builder.append(PARTITION);
        });
        return builder;
    }

    @Override
    protected String getBank() {
        return BankEnum.AIBANK.name();
    }


}
