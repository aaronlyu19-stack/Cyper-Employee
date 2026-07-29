package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.channelcoreapi.constants.credit.RiskAccountOperationEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import cn.caijiajia.channelcoreapi.domain.BaseNotifyBO;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * <pre>
 * 进件申请业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
public class RiskAccountCreditLimitChangeBO extends BaseBO {

    /**
     * 调额明细
     */
    @JSONField(name = "creditLimitChangesDoms")
    private List<RiskAccountCreditLimitChangeDetailBO> riskAccountCreditLimitChangeDetailBOS;

    /**
     * 消息来源
     * ADJUST_LIMIT: 调额
     * OPEN_ACCOUNT: 开户
     */
    private String source;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 调额明细
     *
     * @author wangtaotao
     */
    @Getter
    @Setter
    @ToString
    public static class RiskAccountCreditLimitChangeDetailBO extends BaseNotifyBO {


        /**
         * 业务流水号
         */
        private String bizSerial;

        /**
         * 业务类型
         */
        private String businessType;

        /**
         * 额度节点
         */
        private String nodeCode;

        /**
         * 授信额度-调整后
         */
        private Integer creditLimit;

        /**
         * 可用额度-调整后
         */
        private Integer availableLimit;

        /**
         * 调整额度,调增为正,调减为负
         */
        private Integer adjustLimit;

        /**
         * 授信额度-调整前
         */
        private Integer beforeCreditLimit;

        /**
         * 可用额度-调整前
         */
        private Integer beforeAvailableLimit;

        /**
         * 过期时间
         */
        private String expiredDate;

        /**
         * 调整类型
         * LIMIT_CHANGE_RAISE: 调增
         * LIMIT_CHANGE_DOWN: 调减
         */
        private String event;

        /**
         * 调整类型
         */
        private RiskAccountOperationEnum operation;

    }

}
