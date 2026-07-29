package cn.caijiajia.lendengine.common.preloan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 借款操作记录
 *
 * @author: 郭永康
 * @date 2024-04-23 15:18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendOperationRecordBo {

    private Long id;

    private String uid;

    private String loanLifeToken;

    private String cjjId;

    private String osType;

    private String innerVersion;

    private String borrowVersion;

    private String channel;

    private String bizType;

    private String accountType;

    private String lendType;

    private String lendScene;

    private Integer amount;

    private Integer stage;

    private String repayWay;

    private String bank;

    private String assetId;

    private String reasonCode;

    private String reasonDesc;

    private Integer tryStepTime;

    private Integer schemeStepTime;

    private Integer tryStepFrequency;

    private Integer schemeStepFrequency;

    private Integer submitStepFrequency;

    private Integer vcodeStepFrequency;

    private Integer securityStepFrequency;

    private Integer sureStepFrequency;

    private Date createdAt;

    private Date updatedAt;

    private Date sureStepCurrentDate;

    private Date tryStepCurrentDate;

    private Date schemeStepCurrentDate;

    private Date submitStepCurrentDate;

    private Date vcodeStepCurrentDate;

    private Date securityStepCurrentDate;

    private Integer sureEnterStepFrequency;
}