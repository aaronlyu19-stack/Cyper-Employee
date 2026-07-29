package cn.caijiajia.payment.service.repository.bizdatastatistics.db.po;

import cn.caijiajia.payment.service.repository.bizdatastatistics.constants.BizDataCode;
import cn.caijiajia.payment.service.repository.bizdatastatistics.constants.BizDataPayChannel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * @author liMingLiang
 * @date 2019/12/13
 */
@Data
public class BizDataStatisticsPo {

    @NotNull(message = "bizDataCode 不能为空")
    private BizDataCode bizDataCode;

    @NotNull(message = "targetTradeDate 不能为空")
    private LocalDate targetTradeDate;

    @NotNull(message = "payChannel 不能为空")
    private BizDataPayChannel payChannel;

    @Size(min = 40, max = 40, message = "fingerPrint 的长度有误")
    private String fingerPrint;

    private Long count;
}
