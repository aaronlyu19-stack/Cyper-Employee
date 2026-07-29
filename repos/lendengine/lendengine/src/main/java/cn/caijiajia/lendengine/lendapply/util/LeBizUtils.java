package cn.caijiajia.lendengine.lendapply.util;

import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.EnumUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
@Slf4j
public class LeBizUtils {

    private LeBizUtils() {
    }

    public static boolean isDcp(BizTypeCode bizType) {
        return BizTypeCode.FLASH_PAY == bizType ||
                BizTypeCode.ECOM_PAY == bizType ||
                BizTypeCode.FLASH_PAY_EMPLOYEE == bizType;
    }

    public static boolean isDcpOfBizType(String bizType) {
        Optional<BizTypeCode> bizTypeOptional = EnumUtils.getIfPresent(BizTypeCode.class, bizType);
        if (bizTypeOptional.isPresent()) {
            return isDcp(bizTypeOptional.get());
        }
        LELog.warn(log, null, () -> String.format(ErrorRspCode.ENUM_CONVERT_EXCEPTION.getMsg(), BizTypeCode.class.getSimpleName(), bizType));
        return false;
    }

    public static boolean isDcp(String accountType) {
        return LoanWrapperService.BILL_BUSINESS_TYPE.contains(accountType);
    }

    /**
     * 已废弃的业务流程，日志提示
     */
    public static void entryDeprecated(Logger log, String desc, Object obj) {
        LELog.warn(log, null, () -> LogPayLoad.of(String.format(ErrorRspCode.ENTRY_DEPRECATED.getMsg(), desc), obj));

    }

    /**
     * 从异常描述中解析出真正的message字段，解析失败时返回原异常描述
     */
    public static String parseRealErrorMessage(String rawErrorMsg) {
        String msg = doParseRealErrorMessage(rawErrorMsg);
        if (msg == null) {
            return rawErrorMsg;
        }
        return msg;
    }

    /**
     * 借款路由，借款类型是否为预借款，灰度开关
     */
    public static boolean lendRoutePreLend(LendRouteV3Bo lendRouteV3Bo) {
        if (lendRouteV3Bo.getPreLendGray() != null) {
            return lendRouteV3Bo.getPreLendGray();
        }
        return false;
//        return StringUtils.equals(LendTypeCode.PRELOAN.name(), lendRouteV3Bo.getLendType());
    }

    private static String doParseRealErrorMessage(String rawErrorMsg) {
        try {
            JSONObject json = JSON.parseObject(rawErrorMsg);
            if (json == null) {
                return null;
            }
            return StringUtils.trimToNull(json.getString("message"));
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("异常描述信息解析失败", rawErrorMsg));
            return null;
        }
    }

    public static String concatBizTypeTagCodeSet(Collection<BizTypeTagCode> collection) {
        if (collection == null || collection.isEmpty()) {
            return Strings.EMPTY;
        }
        return collection.stream()
                .filter(Objects::nonNull)
                .map(BizTypeTagCode::name)
                .sorted()
                .collect(Collectors.joining(","));
    }

    public static String concatStringList(Collection<String> collection) {
        if (collection == null || collection.isEmpty()) {
            return Strings.EMPTY;
        }
        return collection.stream()
                .filter(Objects::nonNull)
                .sorted()
                .collect(Collectors.joining(","));
    }
}
