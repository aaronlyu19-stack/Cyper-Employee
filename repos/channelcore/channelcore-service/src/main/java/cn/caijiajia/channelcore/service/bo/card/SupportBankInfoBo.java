package cn.caijiajia.channelcore.service.bo.card;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 支持的银行信息
 *
 * @author shaowei.duan
 * @date 2025/7/7
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SupportBankInfoBo {
    /**
     * 银行唯一编号，数禾体系内自定义且唯一
     */
    private String bankId;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 银行简称
     * 如 "中国工商银行" 简称 "工商银行"
     */
    private String bankShortName;
    /**
     * 银行简称
     * 如中国工商银行:ICBC
     */
    private String bankShortCode;
    /**
     * 银行图标地址
     */
    private String bankIconUrl;
}
