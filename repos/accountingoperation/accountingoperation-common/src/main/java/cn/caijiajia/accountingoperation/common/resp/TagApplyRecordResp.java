package cn.caijiajia.accountingoperation.common.resp;

import lombok.Data;


/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/17 16:47
 */
@Data
public class TagApplyRecordResp {

    private Long id;

    private String assetId;

    private String bank;

    private String lendFund;

    private String orderNo;

    private String stagePlanNo;

    private Integer stagePlan;

    private String tagGroup;

    private String tagType;

    private String tagDate;

    private String batchNo;

    private String tagExtend;

    private String handleStatus;

    private String handleDesc;
}
