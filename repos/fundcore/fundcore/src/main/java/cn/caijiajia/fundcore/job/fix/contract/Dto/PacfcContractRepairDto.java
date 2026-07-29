package cn.caijiajia.fundcore.job.fix.contract.Dto;

import java.util.List;

/**
 * @author liuhai
 * @Date : 2023/6/28
 */
public class PacfcContractRepairDto {
    //补传批次号
    private String batchNo;
    //资方bank
    private String bank;
    //开始日期
    private String startDate;
    //终止日期
    private String endDate;
    //具体日期
    private String reallyDate;
    //具体订单号
    private List<String> stageOrderNoList;
    //上传模式 1.时间范围 2.具体日期 3.订单集合
    private String model;

}
