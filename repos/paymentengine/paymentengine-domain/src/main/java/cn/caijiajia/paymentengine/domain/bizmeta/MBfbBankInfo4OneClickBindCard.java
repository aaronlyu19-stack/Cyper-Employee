package cn.caijiajia.paymentengine.domain.bizmeta;

/**
 *
 **/

import cn.caijiajia.business.starter.annotations.BizMetadata;
import cn.caijiajia.business.starter.annotations.Unique;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Title: 百付宝"一键绑卡"场景支持银行信息
 * Description: 百付宝"一键绑卡"支持银行信息
 * Copyright: 数禾科技 Copyright(c) 2022-05-09
 * Encoding: UNIX UTF-8
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/9 17:53
 */
@BizMetadata("BfbBankInfo4OneClickBindCard")
@Getter
@Setter
public class MBfbBankInfo4OneClickBindCard{
    /**
     * 百付宝"一键绑卡"场景下银行唯一编码
     */
    @Unique
    private String bfbBankCode;
    /**
     * 百付宝渠道的银行名称
     */
    private String bfbBankName;
    /**
     * 支持储蓄卡"一键绑卡"标识
     */
    private String debitCardSupported;
    /**
     * 支持信用卡"一键绑卡"标识
     */
    private String creditCardSupported;
    /**
     * 页面端银行展示顺序（按照数字由小到大）
     */
    private Integer bankShowNo;
}