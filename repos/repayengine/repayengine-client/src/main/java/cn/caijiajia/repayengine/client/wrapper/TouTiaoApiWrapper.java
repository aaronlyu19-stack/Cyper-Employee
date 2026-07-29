package cn.caijiajia.repayengine.client.wrapper;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import lombok.*;

import java.util.Date;

/**
 * @desc：头条渠道的请求分装类
 * @date：2019-09-05 15:41
 * @author：lujie
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TouTiaoApiWrapper {
    private String uid;
    private String bizSerial;
    private String stageOrderNo;
    private String stagePlanNo;
    private String repayApplyNo;
    private String deductBillNo;
    private String incomeSerialNo;
    private String message;
    private Integer repayAmount;
    private Integer stageNo;
    private Integer totalNo;
    private Date deductDateTime;
    private Date repayApplyTime;
    private DeductStatus deductStatus;
}
