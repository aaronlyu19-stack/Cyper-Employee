package cn.caijiajia.fundcore.bo.job;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 资方联合贷子借据对账转换
 *
 * @author huchen
 * @date 2025/09/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubLoanFileRecordConvertBO {

    /**
     *  银行
     */
    private String bank;
    /**
     * 执行时间 yyyyMMdd
     */
    private String executeDate;
    private List<String> typeList = new ArrayList<>();

    /**
     * LEND
     * REPAY
     * COMPENSATION
     */
    private String type;

}
