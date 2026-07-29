package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/18 2:12 PM
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoanCodeDO extends BaseDO{

    /**
     * 账务码ID
     */
    private String loanCodeId;

    /**
     * 账务码配置ID
     */
    private Long loanCodeConfigId;

    /**
     * 业务流水号（外部请求流水号）
     */
    private String bizSerial;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 事件
     */
    private String event;

    /**
     * 是否已推送台账 Y/N
     */
    private Indicator sendAccounting;

    /**
     * 借据号
     */
    private String billNo;

    /**
     * 期供号
     */
    private String termId;

    /**
     * 期数
     */
    private Integer termNo;

    /**
     * 账务码code
     */
    private String loanCode;

    /**
     * 中文名称
     */
    private String loanCodeName;

    /**
     * 成分
     */
    private String balanceComponent;

    /**
     * 交易金额
     */
    private int amount;

    /**
     * 产品
     */
    private String productCd;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 交易时间
     */
    private LocalDateTime tradeDate;

    /**
     * 入账时间(账务系统时间)
     */
    private LocalDateTime incomeDate;

    /**
     * 借据日切逾期状态
     */
    private String billCutDayExceedStatus;

    /**
     * 出账状态
     */
    private Indicator outAccountStatus;

    /**
     * 代偿状态
     */
    private CompensateStatus compensatedStatus;

    /**
     * 回购状态
     */
    private BuybackStatus buyback;

    /**
     * 交易摘要
     */
    private String summary;

    /**
     * 备注
     */
    private String remark;

    /**
     * 归属标
     */
    private String labelOwned;

    /**
     * 应打标，应代偿应分润
     */
    private ActualLabelEnum dueLabel;
    /**
     * 实打标，实代偿实分润
     */
    private ActualLabelEnum actualLabel;

    /**
     * 过程标
     */
    @TagDefinition(tagKind = TagKind.P, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType labelProcess;

    /**
     * 获取标
     */
    @TagDefinition(tagKind = TagKind.O, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType labelObtained;

    /**
     * 核销标
     */
    @TagDefinition(tagKind = TagKind.W, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType labelWriteOff;

    /**
     * 处置标
     */
    @TagDefinition(tagKind = TagKind.H, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType labelHandled;

    /**
     * 扩展字段
     * @see cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO
     */
    private String extraInfo;

    /**
     * 借据类型： - 常规订单 - 联合贷主订单 - 联合贷子订单
     */
    private String loanType;

    /**
     * 原业务流水号
     */
    private String oriBizSerial;

}
