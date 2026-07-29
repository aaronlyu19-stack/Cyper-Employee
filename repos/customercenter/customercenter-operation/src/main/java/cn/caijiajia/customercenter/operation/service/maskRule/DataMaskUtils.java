package cn.caijiajia.customercenter.operation.service.maskRule;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

/**
 * 数据脱敏
 *
 * @author 付晓飞
 * @date 2025/3/20 15:32
 */
@UtilityClass
public class DataMaskUtils {

    // 身份证脱敏规则
    private static final IRule ID_CARD_RULE = new IdCardRule();

    // 银行卡号脱敏规则
    private static final IRule BANK_CARD_RULE = new BankCardRule();

    // 手机号脱敏规则
    private static final IRule PHONE_RULE = new PhoneRule();

    // 邮箱脱敏规则
    private static final IRule EMAIL_RULE = new EmailRule();

    // 姓名脱敏规则
    private static final IRule NAME_RULE = new NameRule();

    // 地址脱敏规则
    private static final IRule ADDRESS_RULE = new AddressRule();

    // 公司名称脱敏规则
    private static final IRule COMPANY_RULE = new CompanyRule();

    /**
     * 银行卡号脱敏
     *
     * @param bankCard      银行卡号
     * @return  脱敏后的银行卡号
     */
    public String maskBankCard(String bankCard) {
        if (StringUtils.isBlank(bankCard)) {
            return bankCard;
        }
        return BANK_CARD_RULE.execute(bankCard);
    }

    /**
     * 身份证脱敏
     *
     * @param certificateNo     身份证号码
     * @return  脱敏后的身份证号码
     */
    public String maskCertificateNo(String certificateNo) {
        if (StringUtils.isBlank(certificateNo)) {
            return certificateNo;
        }
        return ID_CARD_RULE.execute(certificateNo);
    }

    /**
     * 手机号脱敏
     *
     * @param phone     手机号
     * @return  脱敏后的手机号
     */
    public String maskPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            return phone;
        }
        return PHONE_RULE.execute(phone);
    }

    /**
     * 邮箱脱敏
     *
     * @param email     邮箱
     * @return  脱敏后的邮箱
     */
    public String maskEmail(String email) {
        if (StringUtils.isBlank(email)) {
            return email;
        }
        return EMAIL_RULE.execute(email);
    }

    /**
     * 姓名脱敏
     *
     * @param name      姓名
     * @return  脱敏后的姓名
     */
    public String maskName(String name) {
        if (StringUtils.isBlank(name)) {
            return name;
        }
        return NAME_RULE.execute(name);
    }

    /**
     * 地址脱敏
     *
     * @param address       地址
     * @return  脱敏后的地址
     */
    public String maskAddress(String address) {
        if (StringUtils.isBlank(address)) {
            return address;
        }
        return ADDRESS_RULE.execute(address);
    }

    /**
     * 公司名称脱敏
     *
     * @param company       公司名称
     * @return  脱敏后的公司名称
     */
    public String maskCompany(String company) {
        if (StringUtils.isBlank(company)) {
            return company;
        }
        return COMPANY_RULE.execute(company);
    }

}
