package cn.caijiajia.customercenter.customer.verify.items;

import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Date;

import static cn.caijiajia.customercenter.base.constant.CustomerConstant.ID_CARD_LENGTH;

/**
 * 证件信息校验项
 * 1. 校验证件信息是否为空；
 * 2. 若有效期不为空，校验有效期是否正常
 * 3. 若有效期起、止都不为空，校验有效期范围是否正常
 *
 * @author 付晓飞
 * @date 2024/4/25 5:00 下午
 */
@Slf4j
@Component
public class CertificateNoVerifyItem {

    /**
     * 长期字符串
     */
    private static final String LONG_TIME_STR = "长期";

    /**
     * 证件信息校验
     * @param certificateType       证件类型
     * @param certificateNo         证件号码
     * @param certificateValidFrom  证件有效期开始日期
     * @param certificateValidTo    证件有效期结束日期
     * @throws CjjClientException   校验未通过时抛出异常
     */
    public void verify(CertificateType certificateType,
                       String certificateNo,
                       String certificateValidFrom,
                       String certificateValidTo) {
        // 证件类型和证件号码只传一个
        if ((certificateType == null) != StringUtils.isBlank(certificateNo)) {
            ExceptionUtil.throwVerifyException(CodeEnum.CCVE_CERTIFICATE_NO_ERROR, certificateType, certificateNo);
        }
        // 校验证件号码长度（必填场景）
        validateCertificateNoLength(certificateType, certificateNo, false);
        // 校验有效期
        validateCertificateDates(certificateValidFrom, certificateValidTo);
    }

    /**
     * 证件信息更新时校验
     * 使用场景：证件信息更新是上游传入字段是非必填的，只有非空的时候才会进行校验
     * @param certificateType       证件类型
     * @param certificateNo         证件号码
     * @param certificateValidFrom  证件有效期开始日期
     * @param certificateValidTo    证件有效期结束日期
     * @throws CjjClientException   校验未通过时抛出异常
     */
    public void weakVerify(CertificateType certificateType,
                       String certificateNo,
                       String certificateValidFrom,
                       String certificateValidTo) {
        // 证件类型默认为身份证
        CertificateType finalCertificateType = certificateType != null ? certificateType : CertificateType.ID_CARD;
        // 校验证件号码长度（非必填场景）
        validateCertificateNoLength(finalCertificateType, certificateNo, true);
        // 校验有效期
        validateCertificateDates(certificateValidFrom, certificateValidTo);
    }

    /**
     * 校验证件号码长度
     *
     * @param certificateType 证件类型
     * @param certificateNo   证件号码
     * @param optional        是否可选（true：证件号码非必填，false：证件号码必填）
     * @throws CjjClientException 校验未通过时抛出异常
     */
    private void validateCertificateNoLength(CertificateType certificateType, String certificateNo, boolean optional) {
        // 如果是可选且证件号码为空，则跳过校验
        if (optional && StringUtils.isBlank(certificateNo)) {
            return;
        }
        // 校验身份证号码长度
        if (CertificateType.ID_CARD == certificateType && StringUtils.isNotBlank(certificateNo)
                && certificateNo.length() != ID_CARD_LENGTH) {
            ExceptionUtil.throwVerifyException(CodeEnum.CCVE_CERTIFICATE_NO_ERROR, certificateType, certificateNo);
        }
    }

    /**
     * 校验证件有效期
     *
     * @param certificateValidFrom 证件有效期开始日期
     * @param certificateValidTo   证件有效期结束日期
     * @throws CjjClientException 校验未通过时抛出异常
     */
    private void validateCertificateDates(String certificateValidFrom, String certificateValidTo) {
        // 校验有效期开始
        if (StringUtils.isNotBlank(certificateValidFrom) && !checkCertificateValidFrom(certificateValidFrom)) {
            ExceptionUtil.throwVerifyException(CodeEnum.CCVE_CERTIFICATE_VALID_FROM_ERROR, certificateValidFrom);
        }
        // 校验有效期结束
        if (StringUtils.isNotBlank(certificateValidTo) && !checkCertificateValidTo(certificateValidTo)) {
            ExceptionUtil.throwVerifyException(CodeEnum.CCVE_CERTIFICATE_VALID_TO_ERROR, certificateValidTo);
        }
        // 校验有效期范围
        validateCertificateDateRange(certificateValidFrom, certificateValidTo);
    }

    /**
     * 校验证件有效期范围
     *
     * @param certificateValidFrom 证件有效期开始日期
     * @param certificateValidTo   证件有效期结束日期
     * @throws CjjClientException 校验未通过时抛出异常
     */
    private void validateCertificateDateRange(String certificateValidFrom, String certificateValidTo) {
        // 如果开始或结束日期为空，无需校验范围
        if (StringUtils.isBlank(certificateValidTo) || StringUtils.isBlank(certificateValidFrom)) {
            return;
        }

        // 如果结束日期是"长期"，则跳过范围校验
        if (certificateValidTo.contains(LONG_TIME_STR)) {
            return;
        }

        // 校验结束日期是否在开始日期之后
        final Date fromDate = DateUtil.parseDate(certificateValidFrom, DateStyle.YYYY_MM_DD1);
        final Date toDate = DateUtil.parseDate(certificateValidTo, DateStyle.YYYY_MM_DD1);
        if (toDate.getTime() < fromDate.getTime()) {
            ExceptionUtil.throwVerifyException(CodeEnum.CCVE_CERTIFICATE_VALID_TO_ERROR, certificateValidTo, certificateValidFrom);
        }
    }


    /**
     * 校验证件有效期开始时间
     *      YYYY.MM.dd 格式，并且在当前时间之前
     * @param certificateValidFrom          证件有效期开始时间
     * @return      true：校验通过 | false 校验未通过
     */
    private boolean checkCertificateValidFrom(String certificateValidFrom) {
        try {
            // 暂时不校验证件有效期时间是否在当前时间之后 todo
//            return DateUtil.parseDate(certificateValidFrom, DateStyle.YYYY_MM_DD1).before(new Date());
            DateUtil.parseDate(certificateValidFrom, DateStyle.YYYY_MM_DD1);
            return true;
        } catch (UnsupportedOperationException | IllegalArgumentException e) {
            log.warn("日期转化异常，certificateValidFrom:{}", certificateValidFrom);
            return false;
        }
    }

    /**
     * 校验证件有效期结束时间
     *      YYYY.MM.dd 格式，或者包含 "长期"
     * @param CertificateValidTo        证件有效期结束时间
     * @return      true：校验通过 | false 校验未通过
     */
    private boolean checkCertificateValidTo(String CertificateValidTo) {
        return CertificateValidTo.contains(LONG_TIME_STR) || DateUtil.checkFormat(CertificateValidTo, DateStyle.YYYY_MM_DD1);
    }

}
