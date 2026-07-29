package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * 已绑卡查询
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Data
@Accessors(chain = true)
public class HtjrQueryCardResponse extends DefaultResponseBody {
    /**
     * 绑卡Id【无绑卡记录，List为空】
     * 合作方生成的绑卡编号，需唯一
     */
    private String bankCardId;
    /**
     * 绑卡状态
     * NORMAL：可用
     * INVALID：失效
     */
    private String status;
    /**
     * 银行名称
     * 例如：工商银行
     */
    private String bankName;
    /**
     * 银行卡号
     */
    private String bankCardNo;
    /**
     * 银行缩写
     * 例如农业银行为：ABC
     */
    private String abbreviation;
    /**
     * 卡bin
     * 例如农业银行借记卡为：622844
     */
    private String bankBin;
    /**
     * 卡类型
     * 1: 借记卡
     * 2: 信用卡
     */
    private String cardType = "1";
    /**
     * 单日限额
     * 单日限额(针对扣款,分为单位)
     * 如：50000，不返回则默认为0
     * 【限额会影响还款换绑卡，若无法获取建议返回固定值】
     */
    private String daysLimit;
    /**
     * 单笔限额
     * 单笔限额(针对扣款,分为单位)
     * 如：50000，不返回则默认为0
     * 【限额会影响还款换绑卡，若无法获取建议返回固定值】
     */
    private String singleLimit;

}
