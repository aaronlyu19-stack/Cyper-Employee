package cn.caijiajia.fundcore.service.fileprocessor;


import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fileprocessor.FileProcessContext;
import cn.caijiajia.fundcore.domain.RepayPlanSnapshot;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.fileprocessor.FileProcessorTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.StringConvertUtils;
import cn.caijiajia.fundrecon.utils.DateStyle;
import cn.caijiajia.fundrecon.utils.DateUtils;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;

/**
 * @desc ：还款计划 文件处理器
 * @auth ：majc
 * @date ：2023/8/17
 **/
@Slf4j
@Order(0)
@Component
public class RepayPlanFileProcessor extends AbstractFileProcessor {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    /**
     * 担保文件路径
     */
    public static final String BANK_GUARANTEE_FILE = "Reconciliation_%s/guarantee/bank_file/";

    public static final String PROCESS_PATH = "Reconciliation_%s/guarantee/process_file/";


    @Override
    public List<FileProcessorTypeEnum> processType() {
        return Lists.newArrayList(FileProcessorTypeEnum.GUA_COMPENSATORY, FileProcessorTypeEnum.GUA_LEND);
    }

    @Override
    protected List<String> buildHeads(String line) {
        List<String> split = split(line, PARTITION);
        return split;
    }

    @Override
    protected StringBuilder buildBo(FileProcessContext context, String line) {
        List<String> dataList = split(line, PARTITION);
        return buildDtsData(context, dataList);
    }

    protected StringBuilder buildDtsData(FileProcessContext context, List<String> dataList) {
        List<String> heads = context.getHeads();
        JSONObject parseJsonObject = parseJsonObject(heads, dataList);
        StageOrder stageOrder = matchStageOrder(parseJsonObject);
        JSONObject dataJson = toJson(stageOrder);
        RepayPlanItemBo repayPlanItemBo = matchRepayPlan(parseJsonObject, stageOrder);
        dataJson.putAll(toJson(repayPlanItemBo));
        StringBuilder builder = new StringBuilder();
        heads.stream().forEach(v -> {
            builder.append(nvl(parseJsonObject.get(v), dataJson.get(v)));
            builder.append(PARTITION);
        });
        return builder;
    }

    protected JSONObject toJson(StageOrder stageOrder) {
        return JSONObject.parseObject(JSONObject.toJSONString(stageOrder));
    }

    protected JSONObject toJson(RepayPlanItemBo repayPlanItemBo) {
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(repayPlanItemBo));
        Field[] declaredFields = repayPlanItemBo.getClass().getDeclaredFields();
        for (Field field : declaredFields) {
            String val = parseDate(repayPlanItemBo, field);
            Optional.ofNullable(val).ifPresent(v -> jsonObject.put(field.getName(), val));
        }
        return jsonObject;
    }

    private String parseDate(RepayPlanItemBo target, Field targetField) {
        if (target == null) {
            return null;
        }
        Object sourceValue = ReflectUtil.getFieldValue(target, targetField);
        if (sourceValue != null && sourceValue instanceof Date) {
            return DateUtils.dateToString((Date) sourceValue, DateStyle.YYYY_MM_DD);
        }
        return null;
    }

    protected String nvl(Object a, Object b) {
        Object result = a;
        if (a == null || StringUtils.isEmpty(a.toString())) {
            result = b;
        }
        if (result instanceof Date) {
            return Optional.ofNullable(DateUtils.dateToString((Date) result, DateStyle.YYYY_MM_DD)).orElse("");
        }
        return Optional.ofNullable(result).orElse("").toString().trim();
    }

    protected RepayPlanItemBo matchRepayPlan(JSONObject parseJsonObject, StageOrder stageOrder) {
        RepayPlanItemBo unMatchPlan = JSON.toJavaObject(parseJsonObject, RepayPlanItemBo.class);
        if (stageOrder == null) {
            throw new RuntimeException("文件加工器，无对应分期数据");
        }
        RepayPlanItemBo repayPlanByOrderNo = repayPlanService.getRepayPlanByOrderNo(stageOrder.getStageOrderNo(), unMatchPlan.getStageNo());
        return repayPlanByOrderNo;
    }

    protected StageOrder matchStageOrder(JSONObject parseJsonObject) {
        StageOrder unMatchOrder = JSONObject.toJavaObject(parseJsonObject, StageOrder.class);
        StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(unMatchOrder.getTransSerial());
        if (stageOrder == null) {
            stageOrder = stageOrderService.getStageOrderLoanReceiptNo(unMatchOrder.getTransSerial());
        }
        if (stageOrder == null) {
            stageOrder = stageOrderService.getStageOrderByStageOrderNo(unMatchOrder.getTransSerial());
        }
        if (stageOrder == null) {
            throw new RuntimeException("文件加工器，无对应订单数据");
        }
        return stageOrder;
    }

    protected JSONObject parseJsonObject(List<String> heads, List<String> dataList) {
        // heads  属性字段名
        JSONObject jsonObject = new JSONObject();
        for (int i = 0; i < heads.size(); i++) {
            jsonObject.put(heads.get(i), dataList.get(i));

        }
        return jsonObject;
    }

    /**
     * Reconciliation_%s/guarantee/bank_file/COMPENSATORY/20230801
     *
     * @param context
     * @return
     */
    @Override
    public String srcFileName(FileProcessContext context) {
        Date reconOrderDate = context.getFileDate();
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(BANK_GUARANTEE_FILE, bank));
        fileNameBuilder.append(context.getFileType().name()).append(FILE_PATH_PARTITION);
        fileNameBuilder.append(DateUtils.dateToString(reconOrderDate, DateStyle.YYYYMMDD));

        // S3对账文件路径
        return fileNameBuilder.toString();
    }

    @Override
    public String dtsFileName(FileProcessContext context) {
        Date reconOrderDate = context.getFileDate();
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(PROCESS_PATH, bank));
        fileNameBuilder.append(context.getFileType().name()).append(FILE_PATH_PARTITION);
        fileNameBuilder.append(DateUtils.dateToString(reconOrderDate, DateStyle.YYYYMMDD));

        // S3对账文件路径
        return fileNameBuilder.toString();
    }

    @Override
    protected String getBank() {
        return "DEFAULT";
    }
}
