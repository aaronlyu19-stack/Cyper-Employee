package cn.caijiajia.payment.util;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.hutool.core.text.StrPool;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-07-11
 */
public class PayUtils {

    public static final int DEFAULT_MAKE_FAILURE_MINUTE = 30;

    private PayUtils() {
    }

    public static <T extends Enum<T>> T safetyToEnum(Class<T> clz, String enumStr) {
        return Enums.getIfPresent(clz, enumStr).toJavaUtil().orElseThrow(
            () -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.TRANSFORM_STRING_TO_ENUM_ERROR, enumStr)
        );
    }

    public static boolean isDuplicateKeyException(Throwable e) {
        for (int n = 0; e != null && n < 10; e = e.getCause(), n++) {
            if (e instanceof DuplicateKeyException) {
                return true;
            }
        }
        return false;
    }

    /**
     * 指定时间相比于当前时间是否已经超时了
     */
    public static boolean overtime(Date launchTime, int minutes) {
        LocalDateTime createdAt = LocalDateTime.ofInstant(launchTime.toInstant(), ZoneId.systemDefault());
        Duration duration = Duration.between(createdAt, LocalDateTime.now());
        return duration.toMinutes() > minutes;
    }

    public static boolean isProduction(String env) {
        if (StringUtils.equals("local", env) || StringUtils.equals("dev", env) || StringUtils.equals("sit", env)) {
            return false;
        }
        return true;
    }

    public static boolean isFinalStatus(TransResultStatus status) {
        if (TransResultStatus.FAILED.equals(status) || TransResultStatus.SUCCESS.equals(status)) {
            return true;
        }
        return false;
    }

    public static boolean isUnknownStatus(TransResultStatus status) {
        if (TransResultStatus.UNKNOWN.equals(status)
                || TransResultStatus.INIT.equals(status)
                || TransResultStatus.CREATE.equals(status)
                || TransResultStatus.PREPARE.equals(status)
                || TransResultStatus.APPLY.equals(status)) {
            return true;
        }
        return false;
    }

    public static List<String> getUnknownStatusList() {
        return Lists.newArrayList(TransResultStatus.UNKNOWN.name(), TransResultStatus.INIT.name(), TransResultStatus.CREATE.name(), TransResultStatus.PREPARE.name(), TransResultStatus.PREPARE_MERGE.name(), TransResultStatus.APPLY.name());
    }

    /**
     * 根据商户流水号获取主体类型
     *
     * @param thirdPartyMerchSerial 商户流水号
     * @return 主体类型
     */
    public static EntityTypeEnum getEntityTypeByMerchSerial(String thirdPartyMerchSerial) {
        if (thirdPartyMerchSerial != null && thirdPartyMerchSerial.contains(StrPool.UNDERLINE)) {
            String entityType = thirdPartyMerchSerial.split(StrPool.UNDERLINE)[0];
            if (StringUtils.isNotBlank(entityType) && EntityTypeEnum.XD.name().equals(entityType)) {
                return EntityTypeEnum.XD;
            }
        }
        return EntityTypeEnum.SH;
    }

}
