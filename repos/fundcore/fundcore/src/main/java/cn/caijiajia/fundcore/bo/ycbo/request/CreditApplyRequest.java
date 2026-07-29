package cn.caijiajia.fundcore.bo.ycbo.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author wangjingyuan
 * @Date 2019-04-11 10:54
 * @Version 1.0
 **/
public class CreditApplyRequest extends BaseRequest<CreditApplyRequest.CreditApplyReqBo> {


    @Getter
    @Setter
    @Builder
    public static class CreditApplyReqBo {
        /**
         * 申请流水号
         */
        private String tradeFlowNo;

        /**
         * 进件来源
         */
        private String channel;

        /**
         * 申请日期
         */
        private String applyDate;

        /**
         * 授信审批类型
         * 1-首次申请
         * 2-非首次申请
         */
        private String applyType;
        /**
         * 额度品种代码，固定发送XT-FQL-001
         */
        private String loanType;

        /**
         * 角色
         * 1|借款人
         * 2|交易对手
         * 3|抵质押人、担保人（贷款类）
         * 4|抵质押人/担保人
         * 5|委托人
         * 6|托管人
         * 7|付费对象
         * 8|债务人
         */
        private String rivalRoles;

        /**
         * 授信申请金额 (单位：元)
         */
        private BigDecimal applyAmt;

        /**
         * 申请期限
         */
        private String applyTerm;
        /**
         * 申请期限类型
         * D-按天
         * M-按月
         */
        private String applyTermType;

        /**
         * 证件类型
         * 20-身份证
         * 22-护照
         * 23-军官证
         * 24-士兵证
         * 25-港澳居民来往内地通行证
         * 26-台湾居民来往大陆通行证
         * 默认传：20身份证
         */
        private String certType;

        /**
         * 证件号码
         */
        private String certNo;

        /**
         * 客户名称
         */
        private String custName;

        /**
         * 婚姻状况（非必传项）
         * 10-未婚
         * 20-已婚
         * 40-离异
         * 50-丧偶
         * 90-其他
         */
        private String maritalStatus;

        /**
         * 手机号,对应银行预留手机号
         */
        private String cellPhone;

        /**
         * 邮箱（非必传项）
         */
        private String email;

        /**
         * QQ号（非必传项）
         */
        private String qqNo;

        /**
         * 微信号（非必传项）
         */
        private String wechatNo;

        /**
         * 最高学历
         * 00-硕士及以上
         * 10-本科
         * 20-大专
         * 30-高中
         * 40-初中及以下
         */
        private String highestEdu;

        /**
         * 最高学位
         * 0-其他
         * 1-名誉博士
         * 2-博士
         * 3-硕士
         * 4-学士
         * 9-未知
         */
        private String indivDegree;

        /**
         * 职业
         * 1|政府部门
         * 2|教科文
         * 3|金融
         * 4|商贸
         * 5|房地产
         * 6|制造业
         * 7|自由职业
         * 8|其他
         */
        private String jobType;

        /**
         * 单位所属行业
         */
        private String companyIndustry;

        /**
         * 职务
         * 1|高级领导
         * 2|中级领导
         * 3|一般员工
         * 4|其他
         * 9|未知
         */
        private String job;

        /**
         * 职称
         * 0|无
         * 1|高级
         * 2|中级
         * 3|初级
         * 9|未知
         */
        private String titles;

        /**
         * 居住状况
         * 1-自置；
         * 2-按揭；
         * 3-亲属楼宇；
         * 4-集体宿舍；
         * 5-租房；
         * 6-共有住宅；
         * 7-其他；
         * 9-未知。
         * 默认可送9
         */
        private String liveStatus;

        /**
         * 个人月收入（单位：元）
         */
        private BigDecimal personalIncome;

        /**
         * 家庭月收入（单位：元）
         * 默认可送0
         */
        private BigDecimal familyIncome;

        /**
         * 身份证地址
         */
        private String idAddress;

        /**
         * 放款账号（非必传项）
         */
        private String loanAccountNo;

        /**
         * 放款账号开户名（非必传项）
         */
        private String loanAccountName;

        /**
         * 放款账号总行号（非必传项）
         */
        private String loanAccountBankNo;

        /**
         * 放款账号账号类型（非必传项）
         * 01-个人账户
         * 02-对公账户
         */
        private String loanAccountType;

        /**
         * 放款账号-支行名称（非必传项）
         */
        private String loanBranchName;

        /**
         * 放款账号-城市代码（非必传项）
         * 默认送广东省广州市
         */
        private String loanBankCityNo;

        /**
         * 还款账号  16位
         */
        private String repayAccountNo;

        /**
         * 还款账号开户名
         */
        private String repayAccountName;

        /**
         * 还款账号总行号
         */
        private String repayAccountBankNo;

        /**
         * 还款账号账号类型
         * 01-个人账户
         * 02-对公账户
         */
        private String repayAccountType;
        /**
         * 还款账号-支行名称
         */
        private String repayBranchName;

        /**
         * 还款账号-城市代码
         */
        private String repayBankCityNo;

        /**
         * 现住房城市
         */
        private String liveCity;

        /**
         * 现住房地址（非必传项）
         */
        private String liveAddr;

        /**
         * 现单位名称（非必传项）
         */
        private String empName;

        /**
         * 办公电话(区号)（非必传项）
         */
        private String empZone;

        /**
         * 办公电话 （非必传项）
         */
        private String empTel;

        /**
         * 办公电话(分机号)（非必传项）
         */
        private String empTelSub;

        /**
         * 现单位邮编（非必传项）
         */
        private String empZip;

        /**
         * 现单位城市（非必传项）
         */
        private String empCity;

        /**
         * 现单位地址（非必传项）
         */
        private String empAddr;

        /**
         * 最近一次提款日期
         */
        private String lastDrawDate;

        /**
         * 决策依据
         */
        private String decisionBasic;

        /**
         * 联系人信息数组
         */
        private List<RelInfo> relarrayinfo;


        /**
         * 信托产品编号
         */
        private String trustProdCode;

    }

    @Getter
    @Setter
    @Builder
    public static class RelInfo {

        /**
         * 联系人名称
         */
        private String relName;

        /**
         * 联系人与申请人关系（非必传项）
         * 01 父母
         * 02 子女及兄弟姐妹
         * 03 同事
         * 04 同学
         * 05 朋友
         * 06 配偶
         * 07 亲属
         * 99 其他
         */
        private String relRelation;

        /**
         * 联系人证件类型（非必传项）
         * 20-身份证
         * 22- 护照
         * 23-军官证
         * 24-士兵证
         * 25-港澳居民来往内地通行证
         * 26-台湾居民来往大陆通行证
         */
        private String relType;

        /**
         * 联系人证件号（非必传项）
         */
        private String relCertNo;

        /**
         * 联系人电话
         */
        private String relMobile;

    }
}
