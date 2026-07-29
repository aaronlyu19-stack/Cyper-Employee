package cn.caijiajia.customercenter.customer.service.datafix;

import cn.caijiajia.customercenter.common.dataphin.anotations.DPColumn;
import cn.caijiajia.customercenter.common.dataphin.anotations.DPTable;
import lombok.Getter;
import lombok.Setter;

/**
 * Title: 客户号码服务修复数据表
 * Description: 客户号码服务修复数据表
 * Copyright: 数禾科技 Copyright(c) 2025-02-21
 *
 * @author 付晓飞
 * @date 2025/2/21 11:31
 */
@Getter
@Setter
@DPTable(app = "dp", schema = "ads_app_wiener", table = "ads_app_wiener_customer_collection_fix")
public class AdsAppWienerCustomerContactCollectionFix {

    /**
     * 用户uid
     */
    @DPColumn(column = "uid", comment = "用户uid")
    private String uid;

    /**
     * 号码类型
     */
    @DPColumn(column = "phone_type", comment = "号码类型")
    private String phoneType;

}
