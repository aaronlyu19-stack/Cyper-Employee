package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.List;

/**
 * @author handian
 * @Date 2022/6/8 16:44
 * @Description:
 */
public class LightUtils {

    public static String accountTypeSql = " account_type in ('TRAFFIC_TRANSFER', 'TT_CASH','API_LIGHT')";

    private static List<String> priAccountTypes = Lists.newArrayList(
            PayBusinessTypeEnum.TRAFFIC_TRANSFER.name(),
            PayBusinessTypeEnum.TT_CASH.name(),
            PayBusinessTypeEnum.API_LIGHT.name());

    /**
     * 轻资产accountType/businessType
     */
    public static List<String> accountTypes = Collections.unmodifiableList(priAccountTypes);

    /**
     * 计算轻资产accountType by bizType
     *
     * @param bizTypeCode
     * @return
     */
    public static String calAccountType(BizTypeCode bizTypeCode) {
        Args.notNull(bizTypeCode, "bizTypeCode不能为空");
        if (BizTypeCode.isBalanceTransfer(bizTypeCode)) {
            return PayBusinessTypeEnum.TRAFFIC_TRANSFER.name();
        } else if (BizTypeCode.isCash(bizTypeCode)) {
            return PayBusinessTypeEnum.TT_CASH.toString();
        }
        return bizTypeCode.name();
    }


}
