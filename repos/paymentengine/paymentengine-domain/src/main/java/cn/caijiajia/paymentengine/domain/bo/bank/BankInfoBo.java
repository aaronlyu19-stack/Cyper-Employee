package cn.caijiajia.paymentengine.domain.bo.bank;

import cn.caijiajia.business.starter.annotations.Unique;
import lombok.*;

import java.util.List;

/**
 *
 **/

/**
 * Title: 银行基础信息公共数据库
 * Description: 银行基础信息公共数据库
 * Copyright: 数禾科技 Copyright(c) 2022-05-09
 * Encoding: UNIX UTF-8
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/9 17:52
 */
@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BankInfoBo {
    /**
     * 银行唯一编号，数禾体系内自定义且唯一
     */
    @Unique
    private String bankId;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 银行简称，如"中国工商银行"简称"工商银行"
     */
    private String bankShortName;
    /**
     * 银行简称编码，如中国工商银行:ICBC
     */
    private String bankShortCode;
    /**
     * 银行别名，支持多值。如"浦发银行"别名"上海浦东发展银行"、"浦发银行"
     */
    private List<String> bankAlias;
    /**
     * 银行客服电话
     */
    private String bankPhone;
    /**
     * 银行图标地址
     */
    private String bankIconUrl;
    /**
     * 是否数禾银行卡体系默认支持银行
     */
    private String defaultSupported;
    /**
     * 银行机构号（中国银联提供）
     */
    private String bankId4UnionPay;
}