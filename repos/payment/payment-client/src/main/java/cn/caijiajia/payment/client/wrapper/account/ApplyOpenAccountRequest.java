package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.paygw.BasePayGwRequest;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.domain.dto.account.AccountFileDo;
import lombok.Data;

import java.util.Date;
import java.util.List;


/**
 * 申请开户
 *
 * @author: wuqingwu
 * @create: 2025/05/09 15:32
 */
@Data
public class ApplyOpenAccountRequest extends BasePayGwRequest {

        /**
         * 外部交互流水号
         */
        private String outBizSerial;

        /**
         * 商户号
         */
        private String merchantId;

        /**
         * 社会统一信用代码
         */
        private String socialCreditCode;

        /**
         * 营业开始日期
         */
        private Date businessStartDate;

        /**
         * 营业结束日期
         */
        private Date businessEndDate;

        /**
         * 注册地址
         */
        private String registerAddress;

        /**
         * 注册资本
         */
        private Long registerCapital;

        /**
         * 联系人手机号
         */
        private String phoneNumber;

        /**
         * 法人姓名
         */
        private String legalPersonName;

        /**
         * 法人身份证号
         */
        private String legalPersonIdNo;

        /**
         * 法人身份证开始日期
         */
        private Date legalPersonIdStartDate;

        /**
         * 法人身份证结束日期
         */
        private Date legalPersonIdEndDate;

        /**
         * 经办人姓名
         */
        private String agentName;

        /**
         * 经办人身份证号
         */
        private String agentIdNo;

        /**
         * 经办人身份证开始日期
         */
        private Date agentIdStartDate;

        /**
         * 经办人身份证结束日期
         */
        private Date agentIdEndDate;

        /**
         * 对公账户名称
         */
        private String corporateAccountName;

        /**
         * 对公账户银行卡号
         */
        private String corporateAccountCardNo;

        /**
         * 开户行名称
         */
        private String bankName;

        /**
         * 开户行行号
         */
        private String bankBranchCode;

        /**
         * 文件信息
         */
        private List<AccountFileDo> fileDos;

        /**
         * 企业信息
         */
        private AccountDo accountDo;
}
