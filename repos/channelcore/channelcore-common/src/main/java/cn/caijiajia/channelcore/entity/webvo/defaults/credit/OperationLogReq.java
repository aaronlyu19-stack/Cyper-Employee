package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OperationLogReq {

    private String lawId;

    private String operator;

    private Date operateAt;

    private String operateStateBefore;

    private String operateStateAfter;

    private String operateRemark;
}
