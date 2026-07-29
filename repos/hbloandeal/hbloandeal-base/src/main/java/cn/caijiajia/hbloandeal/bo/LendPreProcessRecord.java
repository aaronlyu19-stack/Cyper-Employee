package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * @Author: gyk
 * @Description: 预借款流程记录
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPreProcessRecord {

    /** 用户ID */
    private String uid;

    /** 设备ID */
    private String cjjId;

    /** 设备类型 iOS-i,安卓-a*/
    private String osType;

    /** 内部版本号 */
    private String innVer;

    /** 链接标识的业务类型 ‘BALANCE_TRANSFER’/‘CASH’/‘HUGE_LOAN’/‘BUSINESS_LOAN’/‘HB_IMPREST’*/
    private String bsyType;

    /** 流程阶段 预借款第一步，预借款方案试算，预借款方案提交，预借款方案确认，预借款路由筛选，预借款借款提交*/
    private String processStep;

    /** 拦截原因码 */
    private String reasonCode;

    /** 拦截描述 */
    private String reasonDesc;

    /** 记录创建时间*/
    private String createdAt;

    /** 记录更新时间*/
    private String updatedAt;

    /** 对应loanLifeToken，串联用户的整个借款过程，用户每次从入口进入，都需要重新生成*/
    private String bizSerial;

    /** 资方（取最新一次）*/
    private String assetBank;

    /** 资金包（取最新一次）*/
    private String assetId;
}
