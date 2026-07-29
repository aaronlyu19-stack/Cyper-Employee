package cn.caijiajia.accountingoperation.constant;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Set;

/**
 * Date:2019/1/15
 * Time:下午3:02
 *
 * @author:lilongsheng
 */

public class AccountingoperationConstants {
    public static final String HFB = "HFB";

    public static final String WORK_ORDER_SEQ_KEY = "loan_work_order_no";

    public static final List<String> ALLOW_APPROVE_STATUSES =
            Lists.newArrayList(WorkOrderStatusEnum.PENDING.toString(), WorkOrderStatusEnum.APPROVING.toString());

    public static final String PROCESSID_P001 = "P001";
    public static final String PROCESSID_P002 = "P002";
    public static final String PROCESSID_P003 = "P003";

    public static final String PROCESSID_P004 = "P004";
    public static final String PROCESSID_P005 = "P005";
    public static final String PROCESSID_P006 = "P006";
    public static final String PROCESSID_P007 = "P007";
    public static final String PROCESSID = "processId";

    public static final String PROCESSEND = "processEnd";

    public static final String CONTINUEDEDUCT = "continueDeduct";
    public static final Set<String> STATUS_LENDING_EXCEED = Sets.newHashSet(StageOrderStatusEnum.LENDING.name(), StageOrderStatusEnum.EXCEED.name());

    public static final int MANUAL_DEDUCT_DETAIL_MAX_SIZE = 2000;

}
