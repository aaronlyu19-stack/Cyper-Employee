package cn.caijiajia.hbloandeal.bo.sensor.repay;

import lombok.*;

import java.util.List;

/**
 * Created by Terry on 2019/10/28.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayCheckSensorMessage extends BaseRepaySensorMessage {
    private String rejectReason;
    private int rejectErrorCode;
    private boolean rejected;

    private List<String> orderNoList;
    private List<String> stageNoList;
    private List<String> bankList;
    private Integer amount;
}
