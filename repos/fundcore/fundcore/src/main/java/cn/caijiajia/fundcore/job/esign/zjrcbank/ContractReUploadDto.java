package cn.caijiajia.fundcore.job.esign.zjrcbank;

import lombok.*;

import java.util.List;

/**
 * @author liuhai
 * @Date : 2023/4/11
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ContractReUploadDto {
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
    //interfaceId
    private String interfaceId;
    //OSS文件地址
    private String ossFilePath;
    //协议type
    private String contractType;

}