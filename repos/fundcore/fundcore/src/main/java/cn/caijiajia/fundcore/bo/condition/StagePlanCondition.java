package cn.caijiajia.fundcore.bo.condition;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StagePlanCondition {

    private String stageOrderNo;

    private Integer idGreater;

    private List<Integer> stageNoList;

    private Date repayDate;

    private List<Date> hbRepaidTimeBetween;

    private Date hbRepaidTimeLessThan;

    private Date hbRepaidTimeGreaterOrEqual;

    private Date repayDateLessOrEqual;

    private Date repayDateLess;

    private Date repayDateGreaterOrEqual;

    private Date repayDateGreater;

    private String fundStatus;

    private String hbStatus;

    private String hbPreStatus;

    private String fundPreStatus;

    private String assetId;

    private String reconState;

    private Boolean isMargin;

    private String orderBy;

    private Integer begin;

    private Integer limit;

    /**
     * 债转标记
     */
    private String debtTransferLabel;



}
