package cn.caijiajia.payment.repository.dto;

import javax.annotation.Generated;
import java.util.Date;

public class TBizDataStatistics {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.id")
    private Long id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.uid")
    private String uid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.biz_data_code")
    private String bizDataCode;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.pay_channel")
    private String payChannel;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.trade_date")
    private Date tradeDate;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.finger_print")
    private String fingerPrint;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.count")
    private Long count;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.created_at")
    private Date createdAt;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.created_by")
    private String createdBy;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.updated_at")
    private Date updatedAt;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.updated_by")
    private String updatedBy;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.id")
    public Long getId() {
        return id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.id")
    public void setId(Long id) {
        this.id = id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.uid")
    public String getUid() {
        return uid;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.uid")
    public void setUid(String uid) {
        this.uid = uid == null ? null : uid.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.biz_data_code")
    public String getBizDataCode() {
        return bizDataCode;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.biz_data_code")
    public void setBizDataCode(String bizDataCode) {
        this.bizDataCode = bizDataCode == null ? null : bizDataCode.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.pay_channel")
    public String getPayChannel() {
        return payChannel;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.pay_channel")
    public void setPayChannel(String payChannel) {
        this.payChannel = payChannel == null ? null : payChannel.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.trade_date")
    public Date getTradeDate() {
        return tradeDate;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.trade_date")
    public void setTradeDate(Date tradeDate) {
        this.tradeDate = tradeDate;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.finger_print")
    public String getFingerPrint() {
        return fingerPrint;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.finger_print")
    public void setFingerPrint(String fingerPrint) {
        this.fingerPrint = fingerPrint == null ? null : fingerPrint.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.count")
    public Long getCount() {
        return count;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.count")
    public void setCount(Long count) {
        this.count = count;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.created_at")
    public Date getCreatedAt() {
        return createdAt;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.created_at")
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.created_by")
    public String getCreatedBy() {
        return createdBy;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.created_by")
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy == null ? null : createdBy.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.updated_at")
    public Date getUpdatedAt() {
        return updatedAt;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.updated_at")
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.updated_by")
    public String getUpdatedBy() {
        return updatedBy;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_data_statistics.updated_by")
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy == null ? null : updatedBy.trim();
    }
}