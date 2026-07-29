package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingQueryDef;
import lombok.Data;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/14 14:49
 */

@Data
public class OrderInfoPagingQueryDef extends PagingQueryDef {

    private String accountNo;

    private String customerNo;

    private String mobile;

    private String orderNo;

    private String orderStatus;

    private String name;

    private String identificationNo;

    private String businessType;

    private String orderBegin;

    private String orderEnd;

    private String uid;

    private String channel;

    private String effect;

    private String status;

    private String companyBody;

    private String bank;
}
