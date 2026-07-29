package cn.caijiajia.channelcoreapi.domain.repay;

import java.time.LocalDateTime;
import java.util.Map;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.repay.DeductTagEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 还款扩展信息
 *
 * @author: wuqingwu
 * @create: 2025/02/13 18:07
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayExtendInfo {

    /**
     * 绑卡短信流水号
     */
    private String transSerial;

    /**
     * 绑卡流水号
     */
    private String channelBindCardSerial;

    /**
     * 姓名
     */
    private String userName;

    /**
     * 身份证号
     */
    private String identificationNo;

    /**
     * 银行卡号
     */
    private String bankCardNo;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 还款结果是否已通知
     */
    private Indicator repayResultNoticeSuccess;
    /**
     * 还款计划是否已通知
     */
    private Indicator repayPlanNoticeSuccess;
    /**
     * 还款结果通知是否成功发起申请
     */
    private Indicator repayResultNoticeApplySuccess;

    /**
     * 还款结果通知结果码
     */
    private String repayResultNoticeCode;
    /**
     * 还款结果通知结果信息
     */
    private String repayResultNoticeMsg;

    /**
     * 渠道还款结果通知状态
     */
    private ChannelGwStatus repayResultNoticeStatus;

    /**
     * 线上还款是否需要转换成线下还款通知
     */
    private Indicator onlineRepayConvertOfflineResultNotify;

    /**
     * 人工扣款结果状态
     */
    private DeductTagEnum deductTag;

    /**
     * 依赖流水号
     * 逾期结清人工扣款，会拆成两笔；
     * 逾期部分，该参数为空；
     * 结清部分，该参数为对应逾期部分的流水号。
     */
    private String dependentSerial;
    
    /**
     * 渠道个性化数据
     */
    private Map<String,Object> channelParam;

    /**
     * 还款申请发起时间
     */
    private LocalDateTime repayApplyTime;
}
