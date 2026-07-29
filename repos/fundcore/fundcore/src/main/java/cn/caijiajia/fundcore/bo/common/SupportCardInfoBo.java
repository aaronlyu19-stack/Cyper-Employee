package cn.caijiajia.fundcore.bo.common;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author liuchenglong
 * @date 2021/09/18 下午4:13
 */
@Data(staticConstructor = "build")
@Accessors(chain = true)
public class SupportCardInfoBo {

    /**
     * 银行卡类型
     * 1：借记卡
     * 2：信用卡
     */
    private String bankType;

    /**
     * 银行卡
     */
    private String bankName;

    /**
     * 单日限额
     */
    private String daysLimit;

    /**
     * singleLimit
     */
    private String singleLimit;

}
