package cn.caijiajia.fundcore.bo.ycbo.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 粤财额度支用请求报文
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 15:47
 * @Version 1.0
 **/
@Getter
@Setter
public class QuotaHandleRequest extends BaseRequest<QuotaHandleRequest.QuotaHandleReqBo> {

    @Getter
    @Setter
    @Builder
    public static class QuotaHandleReqBo {
        /**
         * 交易流水号
         */
        private String tradeFlowNo;

        /**
         * 进件来源
         */
        private String channel;

        /**
         * 身份证号
         */
        private String certNo;

        /**
         * 授信合同编号
         */
        private String contractNo;

        /**
         * 信托产品编号
         */
        private String trustProdCode;

        /**
         * 支用金额
         */
        private BigDecimal useAmt;

        /**
         * 申请日期
         */
        private String applyDate;

        /**
         * 借款年利率
         */
        private BigDecimal yearInterest;

        /**
         * 资金用途
         * AMT	流动资金
         * BUYG	购买货物/原材料/设备
         * CARC	购车商用
         * CARP	购车自用
         * DEC	装修
         * EDU	教育
         * EPAO	扩大生产/经营
         * FLI	贬值耐用
         * MAR	婚庆
         * OTH	其他
         * STO	保值耐用
         * TOC	资金周转
         * TRA	旅游
         * BP-信用卡余额代偿
         */
        private String loanUse;

        /**
         * 合同性质
         * 1|普通投融资
         * 2|财产权认购
         * 默认可送1
         */
        private String contractType;

        /**
         * 贷款分类
         * 1|流动资金贷款
         * 2|固定资产贷款
         * 3|境外筹资转贷
         * 4|买方信贷
         * 5|出口卖方信贷
         * 6|项目融资
         * 7|其他贷款
         * 8|类贷款业务
         * 默认可送7
         */
        private String loanType;

        /**
         * 征信贷款种类
         * 10|短期贷款
         * 11|短期流动资金贷款
         * 19|短期其他贷款
         * 20|中期贷款
         * 21|中期流动资金贷款
         * 22|中期基建贷款
         * 23|中期技改贷款
         * 29|中期其他贷款
         * 30|长期贷款
         * 31|长期基建贷款
         * 32|长期技改贷款
         * 39|长期其他贷款
         * 40|融资租赁业务
         * 50|证券类融资
         * 51|约定购回式证券交易
         * 52|股票质押融资
         * 59|其他证券类融资
         * 60|公司信用债
         * 61|非金融企业债务融资工具
         * 62|上市公司债
         * 63|发改委审核发行企业债
         * 69|其他公司信用债
         * 如果是12期及以内的，就选19；超过12期，选29；按期限来定。
         */
        private String zxloanKind;

        /**
         * 贷款产品类别
         * 参考T0005，
         * 默认可送F0219-其它消费贷款
         */
        private String loanProductKind;

        /**
         * 提前终止
         * 1|允许
         * 2|不允许
         * 3|附条件允许
         */
        private String allowTerminate;

        /**
         * 五级分类
         * 1|正常
         * 2|关注
         * 3|次级
         * 4|可疑
         * 5|损失
         * 6|违约
         * 默认可送1
         */
        private String assetClass;

        /**
         * 抵质押提醒
         * 1|信用贷款
         * 2|放款前抵质押
         * 3|放款后抵质押
         * 4|担保提醒
         */
        private String collateralWarn;

        /**
         * 担保方式
         * A|质押贷款
         * B|抵押贷款
         * B01|房地产抵押贷款
         * B99|其他抵押贷款
         * C|保证贷款
         * C01|联保贷款
         * C99|其他保证贷款
         * D|信用/免担保贷款
         * E|组合担保
         * Z|其他
         */
        private String aguaraneeType;

        /**
         * 投向行业
         * 1|基础产业
         * 2|房地产
         * 3|证券
         * 4|金融机构
         * 5|工商企业
         * 9|其他
         * 默认可送9
         */
        private String investIndustry;

        /**
         * 行业明细
         * 参照T0001
         * 默认可送o7910-家庭服务(小类)
         */
        private String industryDetail;

        /**
         * 投入分类
         * 参照T0002
         * 默认可送406-实体其他
         */
        private String investType;

        /**
         * 还款来源
         * 1|经营性现金流
         * 2|房地产项目销售收入
         * 3|信托资产转让或出售变现
         * 4|土地出让收入
         * 5|专项费用返还
         * 6|专项税收返还
         * 7|BOT或类似收入
         * 8|财政兜底
         * 9|其他
         * 默认可送9
         */
        private String repaySource;

        /**
         * 签约利率
         */
        private BigDecimal contractRate;

        /**
         * 利息计算方式
         * 1	按年(A/360)
         * 2	按年(A/365)
         * 3	按月(30/360)
         * 4	按日(A/A)
         * 5	按年(A/366)
         */
        private String interestType;

        /**
         * 业务种类细分
         * 11|个人住房贷款
         * 12|个人商用房(包括商住两用)贷款
         * 13|个人住房公积金贷款
         * 21|个人汽车消费贷款
         * 31|个人助学贷款
         * 41|个人经营性贷款
         * 51|农户贷款
         * 71|准贷记卡
         * 81|贷记卡
         * 91|个人消费贷款
         * 99|其他
         */
        private String businessDetail;

        /**
         * 申请期限
         * 期限类型为D、M时必输
         */
        private String applyTerm;

        /**
         * 申请期限类型
         * D	按天
         * M	按月
         */
        private String applyTermType;

        /**
         * 还款方式选项
         * 01-	随借随还
         * 02-	分期
         */
        private String repayMode;

        /**
         * 还款方式
         * 当还款方式选项为分期的时候必传
         * SYS008 等本等息
         * SYS002 等额本息
         */
        private String repayType;

        /**
         * 放款账号
         */
        private String loanAccountNo;

        /**
         * 放款账号开户名
         */
        private String loanAccountName;

        /**
         * 放款账号总行号
         * 见银行码
         */
        private String loanAccountBankNo;

        /**
         * 放款账号账号类型
         * 01个人账户
         * 02对公账户
         */
        private String loanAccountType;

        /**
         * 放款账号-支行名称
         */
        private String loanBranchName;

        /**
         * 放款账号-城市代码
         * 6位国标，参照码表T0003
         */
        private String loanBankCityNo;

        /**
         * 还款账号-非必输项
         */
        private String repayAccountNo;

        /**
         * 还款账号开户名-非必输项
         */
        private String repayAccountName;

        /**
         * 还款账号总行号-非必输项
         * 见银行码
         */
        private String repayAccountBankNo;

        /**
         * 还款账号账号类型-非必输项
         * 01个人账户
         * 02对公账户
         */
        private String repayAccountType;

        /**
         * 还款账号-支行名称-非必输项
         */
        private String repayBranchName;

        /**
         * 还款账号-城市代码 -非必输项
         * <p>
         * 6位国标，参照码表T0003
         */
        private String repayBankCityNo;

        /**
         * 每期还款日类型
         * 1 放款日对日
         * 2 固定日
         */
        private String dueDayOpt;

        /**
         * 还款日-非必输项
         * 如果‘每期还款日’为固定日时，必填
         */
        private String dueDay;

        /**
         * 授信总额度(单位：元)
         */
        private BigDecimal creditLimit;

        /**
         * 剩余可使用额度(单位：元)
         */
        private BigDecimal restLimit;

        /**
         * 当前额度状态
         * 00-	可用
         * 01-	冻结
         */
        private String currentLimitStatus;

    }
}
