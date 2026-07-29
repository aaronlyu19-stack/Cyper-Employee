package cn.caijiajia.accountingoperation.bo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author maxinyu
 * @description: 预约还款控制配置
 * 他人代还控制
 * @date 2023-04-24 16:29
 */
@Data
public class ReserveRepayControlConfigBo {

    /**
     * 他人代还校验开关
     */
    private boolean otherRepaySwitch = false;

    /**
     * 入账金额,超过 金额不支持他人代还
     */
    private long incomelimit = 0;

    /**
     * 结清时间,放款N天内不支持他人代还
     */
    private int settleDays = 0;

    /**
     * 他人代还管控白名单
     */
    private List<String> otherRepayWhitelist;

    /**
     * 用户逾期状态
     */
    private List<String> exceedStatus = new ArrayList<>();

    private int withDrawDay = 30;

    private int paidOutDay = 3;

    private int offlineOrderDay = -3;

    /**
     * 是否读取配置,否:走上面配置,是:走黑灯工厂配置
     */
    private boolean isReadConfigFlag = false;

    /**
     * 入金账户
     */
    private List<RepayAccountControlBo> repayAcct = new ArrayList<>();

    /**
     * 备用退款错误码
     */
    private List<String> backRefundErrorCode = new ArrayList<>();

    /**
     * 他人代还特征相关配置
     */
    private OtherRepayFeatureConfig otherRepayFeatureConfig;

}
