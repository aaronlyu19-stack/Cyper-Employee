package cn.caijiajia.fundcore.domain;

import lombok.*;

import java.util.Date;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerExtendInfo {

    private Long id;

    private String fund;
    private String uid;
    private String assetId;
    /**
     * 禁申期
     */
    private String banApplyDate;
    /**
     * 返回信息
     */
    private String extendInfo;
    private String rsv1;
    private String rsv2;
    private String rsv3;

    private Date createdAt;

    private Date updatedAt;

    /**
     * 客户等级
     */
    private String customerLevel;
    /**
     * 客户等级描述
     */
    private String customerLevelDesc;
}
