package cn.caijiajia.hbloandeal.bo.sensor.repay;

import cn.caijiajia.hbloandeal.common.enums.RepayChannel;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import com.alibaba.fastjson.JSON;
import lombok.*;
import org.apache.commons.lang.BooleanUtils;

import java.util.Arrays;
import java.util.List;

/**
 * Created by Terry on 2019/10/28.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaySubmitSensorMessage extends BaseRepaySensorMessage {
    private static final String CONNECTOR = ",";

    private List<String> orderNoList;
    private List<String> stageNoList;
    private List<String> bankList;
    private Integer amount;
    private RepayBy repayBy;
    private String repayStatus;
    private String failCause;

    public enum RepayBy {
        BANK_CARD, WECHAT
    }

    public static RepaySubmitSensorMessage messageFromRepayLog(RepayLog repayLog) {
        RepaySubmitSensorMessage.RepayBy repayBy = repayLog.getRepayChannel().equals(RepayChannel.BANK.toString())
                ? RepaySubmitSensorMessage.RepayBy.BANK_CARD
                : RepaySubmitSensorMessage.RepayBy.WECHAT;
        String planNoString = repayLog.getPlanNo();
        List<String> stagePlanNoList = JSON.parseObject(planNoString, List.class);
        RepaySubmitSensorMessage message = RepaySubmitSensorMessage.builder()
                .repayBy(repayBy)
                .stageNoList(stagePlanNoList)
                .orderNoList(Arrays.asList(repayLog.getOrderNo().split(CONNECTOR)))
                .amount(repayLog.getSuccessAmount())
                .build();
        message.setUid(repayLog.getUid());
        message.setRepayStatus(repayLog.getStatus());
        message.setFailCause(repayLog.getFailCause());
        message.setRepayFrom(BooleanUtils.isTrue(repayLog.getIsPack()) ? RepayFrom.PACK_REPAY : RepayFrom.DETAIL_REPAY);

        return message;
    }
}
