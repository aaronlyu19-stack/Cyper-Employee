package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 信贷账户映射表
 * Description: 信贷账户映射表
 * Copyright: 数禾科技 Copyright(c) 2025-03-08
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "account_mapping")
public class AccountMappingPo  extends BasePo{
    /**
     * 账户编号
     */
    private String accountType;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 渠道
     */
    private String channel;
}
