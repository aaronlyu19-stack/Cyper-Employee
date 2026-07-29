package cn.caijiajia.accountingoperation.domain;

import lombok.*;

import java.util.Date;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HierarchyRepaymentEntry {

    private Integer id;


    private String hierarchyRepaymentEntryCode;


    private String hierarchyRepaymentEntryName;


    private String hierarchyRepaymentEntryDesciption;


    private String hierarchyRepaymentEntryOrder;


    private Date createdAt;


    private String createdBy;


    private Date updatedAt;


    private String updatedBy;


    private String start;


    private String flage;

    private String entryOrdersCaption;

}