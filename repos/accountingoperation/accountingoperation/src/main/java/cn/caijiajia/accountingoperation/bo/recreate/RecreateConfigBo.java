package cn.caijiajia.accountingoperation.bo.recreate;

import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Setter
@Getter
public class RecreateConfigBo {
    /*** 过期天数*/
    private Integer dueDays = 1;
    /*** bpm process key***/
    private String bpmProcessKey = "accountingoperation_recreate_order_work_flow";
    /*** 文件上传最大行数 ***/
    private int uploadMaxRow = 1000;
    /*** 异步处理线程数 ***/
    private int uploadAsyncCount = 5;
    /*** 开放的银行 ***/
    private List<String> openBanks = Lists.newArrayList();
    /*** 失败重试订单 ***/
    private Map<String, String> failRetryOrders = new HashMap<>();

    /*** 拒绝的业务类型 ***/
    private List<String> rejectBizTypes = Lists.newArrayList(BusinessTypeEnum.HUGE_LOAN.name(),
            BusinessTypeEnum.JXD.name(), BusinessTypeEnum.JXD_API.name());

    /**** 重试幂等控制 ***/
    private Map<String,String> adjustLimitRetryOrder = new HashMap<>();

    /**** 临时额度过期小时 ***/
    private Integer limitExpireHours = 24;

}
