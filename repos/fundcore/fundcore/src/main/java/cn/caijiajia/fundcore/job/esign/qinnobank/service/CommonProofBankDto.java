package cn.caijiajia.fundcore.job.esign.qinnobank.service;

import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import lombok.*;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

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
public class CommonProofBankDto {
    /**
     * 请求资方
     */
    private String bank;

    /**
     * oss 文件路径
     */
    private String ossPath;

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
    private List<CommonProofEnum> commonProofEnums;

    /**
     * 订单号
     */
    private List<String> orderNos;

    /**
     * 文件传输模式
     */
    private Boolean sftpModel ;

    /**
     * 日期模式(用户支持资方D+n才能给到凭证的情况,一般不需要申请,直接入库即可)
     */
    private String day ;

    /**
     * 支持凭证by资金包配置,信托类项目数据需要隔离,文件区分开来
     */
    private String assetId ;

    /**
     * 强制重新拉取
     */
    private Boolean forceReload ;


    /**
     * 获取初始日期增强
     * sea
     */
    public Date bizStartDate( ) {
        if (StringUtils.isNotBlank(this.startDate)) {
            return DateUtils.stringToDate(this.startDate, DateStyle.YYYY_MM_DD_EN);
        }
        return LocalDateUtils.localDateToDate(LocalDate.now().minusDays(1));
    }

    /**
     * 获取初始日期增强
     * sea
     */
    public Date bizStartDate(String day) {
        if (StringUtils.isNotBlank(this.startDate)) {
            return DateUtils.stringToDate(this.startDate, DateStyle.YYYY_MM_DD_EN);
        }
        this.startDate=DateUtils.dateToString(LocalDateUtils.localDateToDate(LocalDate.now().minusDays(Integer.parseInt(day))),DateStyle.YYYY_MM_DD_EN);
        return LocalDateUtils.localDateToDate(LocalDate.now().minusDays(Integer.parseInt(day)));
    }

    /**
     * 获取截止日期
     * sea
     */
    public Date bizEndDate() {
        if (StringUtils.isNotBlank(this.endDate)) {
            return DateUtils.stringToDate(this.endDate, DateStyle.YYYY_MM_DD_EN);
        }
        if (StringUtils.isNotBlank(this.startDate)) {
            return DateUtils.addDay(DateUtils.stringToDate(this.startDate, DateStyle.YYYY_MM_DD_EN), 1);
        }
        return DateUtils.getOnDayEndDate();
    }


}
