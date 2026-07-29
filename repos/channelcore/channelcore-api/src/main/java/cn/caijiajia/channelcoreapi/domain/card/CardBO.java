package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 卡业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CardBO {

    /**
     * 发卡行识别码
     */
    private String cardBin;
    /**
     * 卡号长度
     */
    private Integer length;
    /**
     * 卡名(eg.中银JCB卡金卡)
     */
    private String cardName;
    /**
     * 卡类型 CREDIT， DEBI
     */
    private String cardType;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 银联银行代码,01030000
     */
    private String unipayBankCode;
    /**
     * 银行英文简称
     */
    private String baofuBankCode;
    /**
     * 银行英文简称-支付约定
     */
    private String bankCode;
    /**
     * 总行英文简称
     */
    private String supernetBankCode;
    /**
     * 总行行号
     */
    private String supernetBankNo;
    /**
     * 卡id
     */
    private String cardId;
    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 客户号
     */
    private String customerNo;
    /**
     * 借款流水号
     */
    private String lendSerial;
    /**
     * 信用卡限额
     */
    private Integer creditCardLimit;
    /**
     * 信用卡还款日
     */
    private String creditCardDueDate;
    /**
     * 绑定渠道
     */
    private List<String> bindChannels;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * uid
     */
    private String uid;
    /**
     * 用户姓名
     */
    private String name;
    /**
     * API渠道
     */
    private String channel;
    /**
     * 证件类型
     */
    private Integer certificateType;
    /**
     * 证件号
     */
    private String certificateNo;
    /**
     * 修改时间
     */
    private LocalDateTime updatedAt;
    /**
     * 数据来源
     */
    private String dataSource;
    /**
     * 是否默认还款卡
     * Y：是
     * <p>
     * N：否
     */
    private Indicator defaultRepayCard;
    /**
     * 是否默认借款卡
     * Y：是
     * <p>
     * N：否
     */
    private Indicator defaultLendCard;
}
