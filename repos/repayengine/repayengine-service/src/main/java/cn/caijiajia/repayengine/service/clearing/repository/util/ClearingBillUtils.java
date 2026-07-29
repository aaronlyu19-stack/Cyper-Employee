package cn.caijiajia.repayengine.service.clearing.repository.util;

import cn.caijiajia.repayengine.common.enums.SplitBizType;
import cn.caijiajia.repayengine.common.enums.SplitProfitsType;
import cn.caijiajia.repayengine.repository.dto.TClearingBill;
import cn.caijiajia.repayengine.service.clearing.repository.constant.ClaimStatusEnum;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.clearing.repository.dto.billextend.ClearingBillExtend;
import cn.caijiajia.repayengine.service.clearing.repository.dto.billextend.ClearingParam;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/5/7
 */
public class ClearingBillUtils {

    private ClearingBillUtils() {
    }

    public static ClearingBill convert(TClearingBill tClearingBill, ModelMapper modelMapper) {
        ClearingBill clearingBill = modelMapper.map(tClearingBill, ClearingBill.class);
        clearingBill.setClearingAmountResult(buildClearingAmountResult(tClearingBill.getClearingAmountResult()));
        clearingBill.setClearingParam(JSON.parseObject(tClearingBill.getClearingParam(), ClearingParam.class));
        clearingBill.setExtend(JSON.parseObject(tClearingBill.getExtend(), ClearingBillExtend.class));
        // 转换splitProfitsType
        if (StringUtils.isNotBlank(tClearingBill.getSplitProfitsType())) {
            clearingBill.setSplitProfitsType(SplitProfitsType.valueOf(tClearingBill.getSplitProfitsType()));
        }
        // 转换splitBizType
        if (StringUtils.isNotBlank(tClearingBill.getSplitBizType())) {
            clearingBill.setSplitBizType(SplitBizType.valueOf(tClearingBill.getSplitBizType()));
        }
        return clearingBill;
    }

    public static TClearingBill convert(ClearingBill clearingBill, ModelMapper modelMapper) {
        TClearingBill tClearingBill = modelMapper.map(clearingBill, TClearingBill.class);
        tClearingBill.setAssetId(StringUtils.trimToEmpty(clearingBill.getAssetId()));
        tClearingBill.setClearingAmountResult(JSON.toJSONString(clearingBill.getClearingAmountResult()));
        tClearingBill.setClearingParam(clearingBill.getClearingParam() != null ? JSON.toJSONString(clearingBill.getClearingParam()) : "{}");
        tClearingBill.setExtend(clearingBill.getExtend() != null ? JSON.toJSONString(clearingBill.getExtend()) : "{}");
        // 转换splitProfitsType
        if (clearingBill.getSplitProfitsType() != null) {
            tClearingBill.setSplitProfitsType(clearingBill.getSplitProfitsType().name());
        }
        // 转换splitBizType
        if (clearingBill.getSplitBizType() != null) {
            tClearingBill.setSplitBizType(clearingBill.getSplitBizType().name());
        }
        return tClearingBill;
    }

    public static ClaimStatusEnum convert(cn.caijiajia.feeclearing.common.constant.ClaimStatusEnum source) {
        if (source == cn.caijiajia.feeclearing.common.constant.ClaimStatusEnum.CLAIMED) {
            return ClaimStatusEnum.CLAIMED;
        }
        return ClaimStatusEnum.UNCLAIMED;
    }

    public static ClaimStatusEnum convert(String claimStatus) {
        if (ClaimStatusEnum.CLAIMED.name().equals(claimStatus)) {
            return ClaimStatusEnum.CLAIMED;
        }
        return ClaimStatusEnum.UNCLAIMED;
    }

    private static Map<String, Integer> buildClearingAmountResult(String clearingAmountResult) {
        JSONObject resultJson = JSON.parseObject(clearingAmountResult);
        Map<String, Integer> map = Maps.newHashMap();
        if (resultJson == null) {
            return map;
        }
        resultJson.forEach((key, value) -> {
            if (StringUtils.isNotBlank(key) && value != null) {
                map.put(key, Integer.parseInt(value.toString()));
            }
        });
        return map;
    }
}
