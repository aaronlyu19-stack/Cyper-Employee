package cn.caijiajia.fundcore.job.esign.qinnobank.qinnoService;

import lombok.*;

/**
 * @ClassName QinoBankCertDto
 * @Description TODO
 * @Author wangweiye
 * @Date 2023/5/12 16:20
 * @Version 1.0
 **/
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class QinoBankCertDto {
    /**
     * 请求资方
     */
    private String bank;

    /**
     * oss标志
     */
    private String ossFlag;

    /**
     * 日期区间标志
     */
    private String dateFlag;

    /**
     * oss文件桶
     */
    private String ossPath;



    /**
     *  d+1数据
     */
    private String yestDay;

    /**
     * 开始时间
     */
    private String stareDate;

    /**
     * 结束时间
     */
    private String endDate;

    /**
     * 结清证明
     */
    private boolean onSettle;

    /**
     * 放款凭证
     */
    private boolean onLending;

    /**
     * 代偿证明
     */
    private boolean onSubstitute;



}
