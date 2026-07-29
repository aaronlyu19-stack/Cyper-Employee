package cn.caijiajia.fundcore.job.certificate.dto;

import cn.caijiajia.fundcore.enums.ApplyTypeEnum;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.*;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;

import java.util.Date;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @ClassName FundCertificateDto
 * @Description 代偿、结清、放款证明任务入参Dto
 * @Author wangweiye
 * @Date 2023/5/12 16:20
 * @Version 1.0
 **/
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class FundCertificateDto {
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
    private String startDate;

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

    /**
     * 校验oss场景参数
     * @return 校验值
     */
    public  boolean isOss() {
        return Objects.equals("OSS", ossFlag);
    }

    /**
     * 校验区间参数
     * @return 校验值
     */
    public boolean isDate() {
        String path = "^(?:(?:1[6-9]|[2-9]\\d)\\d{2})-(?:0?[1-9]|1[0-2])-(?:0?[1-9]|[12]\\d|3[01])$";
        if (StringUtils.isNotBlank(dateFlag)) {
            return Pattern.matches(path, startDate) && Pattern.matches(path, endDate);
        }
        return false;
    }

    /**
     * 获取开始日期,兼容日期范围入参，不传时取昨日
     * @return
     */
    public Date getStartDate() {
        if (isDate()) {
            // 区间日期
            return DateTime.parse(startDate).toDate();
        } else {
            // 昨日
            return DateUtils.getMinusMillisDate(1);
        }
    }

    public void setStartDate(String startDate) {
        if (startDate != null && startDate.matches("\\d+")) {
            this.startDate = DateUtils.dateToString(new Date(Long.parseLong(startDate)), "yyyy-MM-dd");
        } else {
            this.startDate = startDate;
        }
    }

    /**
     * 获取结束日期,兼容日期范围入参，不传时取昨日
     * @return
     */
    public Date getEndDate() {
        if (isDate()) {
            // 区间日期
            return DateTime.parse(endDate).plusDays(1).toDate();
        } else {
            // 昨日
            return DateUtils.getMinusMillisDate(0);
        }
    }

    public void setEndDate(String endDate) {
        if (endDate != null && endDate.matches("\\d+")) {
            this.endDate = DateUtils.dateToString(new Date(Long.parseLong(endDate)), "yyyy-MM-dd");
        } else {
            this.endDate = endDate;
        }
    }

    /**
     * 获取当前的申请类型
     * @author bazhandao
     * @date 2023-06-02
     * @return
     */
    public ApplyTypeEnum getApplyType() {
        if (onLending) {
            return ApplyTypeEnum.LENDINGPROOF;
        } else if (onSubstitute) {
            return ApplyTypeEnum.SUBSTITUTIONPROOF;
        } else if (onSettle) {
            return ApplyTypeEnum.SETTLEMENTPROOF;
        }
        throw new RuntimeException("未知的凭证申请类型!");
    }

}

