package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.lend.LendExtendInfo;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.Optional;

/**
 * 借款记录转换器
 *
 * @author wangtaotao
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {JSON.class, Optional.class, ResponseEnum.class},
        uses = CommonMapping.class)
public interface LendRecordMapper {
    LendRecordMapper INSTANCE = Mappers.getMapper(LendRecordMapper.class);

    /**
     * lendRecord 转换 LendOrder
     * id不转换
     *
     * @param lendRecord lendRecord
     * @return LendOrder
     */
    @Mappings({
            @Mapping(target = "serial", source = "channelLendSerial"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "cuid", source = "cuid"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "orderNo", source = "orderNo"),
            @Mapping(target = "amount", source = "amount"),
            @Mapping(target = "stage", source = "stage"),
            @Mapping(target = "purpose", source = "purpose"),
            @Mapping(target = "message", source = "message"),
            @Mapping(target = "bankCardNo", source = "bankCardNo"),
            @Mapping(target = "lendDate", source = "lendTime"),
            @Mapping(target = "lentTime", source = "lentTime"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "loanStatus", expression = "java(mapLendStatus(lendRecord.getLoanStatus()))"),
            @Mapping(target = "auditStatus", expression = "java(mapLendAuditStatus(lendRecord.getAuditStatus()))"),
    })
    @BeanMapping(ignoreByDefault = true)
    LendOrder lendRecordToLendOrder(LendRecord lendRecord);

    /**
     * lendRecord 转换 lendOrder
     *
     * @param lendOrder  lendOrder
     * @param lendRecord lendRecord
     */
    @InheritConfiguration(name = "lendRecordToLendOrder")
    void updateLendOrder(@MappingTarget LendOrder lendOrder, LendRecord lendRecord);


    /**
     * lendRecord 转换 LendOrderExt
     * id不转换
     *
     * @param lendRecord lendRecord
     * @return LendOrderExt
     */
    @Mappings({
            @Mapping(target = "serial", source = "channelLendSerial"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "innerSerial", source = "lendSerial"),
            @Mapping(target = "businessType", source = "businessType"),
            @Mapping(target = "bank", source = "bank"),
            @Mapping(target = "assetId", source = "assetId"),
            @Mapping(target = "message", source = "message"),
            @Mapping(target = "orderNo", source = "orderNo"),
            @Mapping(target = "couponId", source = "couponId"),
            @Mapping(target = "createdAt", source = "createdAt"),
            @Mapping(target = "updatedAt", source = "updatedAt"),
            @Mapping(target = "status", expression = "java(mapLendExtStatus(lendRecord.getLoanStatus()))"),
            @Mapping(target = "extInfo", source = "lendInfo", qualifiedByName = "mapLendOrderExt"),
    })
    @BeanMapping(ignoreByDefault = true)
    LendOrderExt lendRecordToLendOrderExt(LendRecord lendRecord);

    /**
     * lendOrder,lendOrderExt 转 lendRecord
     *
     * @param lendOrder    借款订单
     * @param lendOrderExt 借款日志
     * @return LendRecord
     */
    @Mapping(target = "channel", source = "lendOrder.channel")
    @Mapping(target = "channelLendSerial", source = "lendOrder.serial")
    @Mapping(target = "lendSerial", source = "lendOrderExt.innerSerial")
    @Mapping(target = "cuid", source = "lendOrder.cuid")
    @Mapping(target = "uid", source = "lendOrder.uid")
    @Mapping(target = "channelLoanId", source = "lendOrder.serial")
    @Mapping(target = "orderNo", source = "lendOrder.orderNo")
    @Mapping(target = "amount", source = "lendOrder.amount")
    @Mapping(target = "stage", source = "lendOrder.stage")
    @Mapping(target = "purpose", source = "lendOrder.purpose")
    @Mapping(target = "auditStatus", source = "lendOrder.auditStatus", qualifiedByName = "mapAuditStatus")
    @Mapping(target = "loanStatus", source = "lendOrder.loanStatus", qualifiedByName = "mapLendRecordStatus")
    @Mapping(target = "businessType", source = "lendOrderExt.businessType")
    @Mapping(target = "bank", source = "lendOrderExt.bank")
    @Mapping(target = "assetId", source = "lendOrderExt.assetId")
    @Mapping(target = "couponId", source = "lendOrderExt.couponId")
    @Mapping(target = "createdAt", source = "lendOrder.createdAt")
    @Mapping(target = "updatedAt", source = "lendOrder.updatedAt")
    @Mapping(target = "code", expression = "java(ResponseEnum.SUCCESS)")
    @Mapping(target = "message", source = "lendOrder.message")
    @Mapping(target = "bankCardNo", source = "lendOrder.bankCardNo")
    @Mapping(target = "lendTime", source = "lendOrder.lendDate")
    @Mapping(target = "lentTime", source = "lendOrder.lentTime")
    @Mapping(target = "lendInfo", expression = "java(Optional.ofNullable(mapLendSubmitBO(lendOrder,lendOrderExt)).map(JSON::toJSONString).orElse(\"{}\"))")
    @Mapping(target = "channelEquityOrderNo", source = "lendOrderExt.channelEquityOrderNo")
    @Mapping(target = "equityOrderNo", source = "lendOrderExt.equityOrderNo")
    @Mapping(target = "equityCode", source = "lendOrderExt.equityCode")
    @Mapping(target = "equityToken", source = "lendOrderExt.equityToken")
    @BeanMapping(ignoreByDefault = true)
    LendRecord lendOrderToLendRecord(LendOrder lendOrder, LendOrderExt lendOrderExt);

    /**
     * 转换借款提交对象
     *
     * @param lendOrder    借款订单
     * @param lendOrderExt 借款日志
     * @return 借款提交对象
     */
    @Mapping(target = "channel", source = "lendOrderExt.channel")
    @Mapping(target = "cuid", source = "lendOrder.cuid")
    @Mapping(target = "uid", source = "lendOrderExt.uid")
    @Mapping(target = "lendSerial", source = "lendOrderExt.innerSerial")
    @Mapping(target = "channelLendSerial", source = "lendOrderExt.serial")
    @Mapping(target = "channelLoanId", source = "lendOrderExt.serial")
    @Mapping(target = "amount", source = "lendOrder.amount")
    @Mapping(target = "stage", source = "lendOrder.stage")
    @Mapping(target = "purpose", source = "lendOrder.purpose")
    @Mapping(target = "bankCardNo", source = "lendOrder.bankCardNo")
    @Mapping(target = "couponId", source = "lendOrderExt.couponId")
    @Mapping(target = "bank", source = "lendOrderExt.bank")
    @Mapping(target = "assetId", source = "lendOrderExt.assetId")
    @Mapping(target = "orderNo", source = "lendOrder.orderNo")
    @Mapping(target = "rightOrderNo", source = "lendOrderExt.equityOrderNo")
    @Mapping(target = "lendStatus", source = "lendOrder.loanStatus", qualifiedByName = "mapLendRecordStatus")
    @Mapping(target = "businessType", source = "lendOrderExt.businessType")
    @Mapping(target = "lentTime", source = "lendOrder.lentTime")
    @Mapping(target = "auditStatus", source = "lendOrder.auditStatus")
    @Mapping(target = "lendToken", source = "lendOrderExt.equityToken")
    @Mapping(target = "channelEquityOrderNo", source = "lendOrderExt.channelEquityOrderNo")
    @Mapping(target = "extendInfo", source = "lendOrderExt.extInfo", qualifiedByName = "mapLendExtendInfo")
    @BeanMapping(ignoreByDefault = true)
    LendSubmitBO mapLendSubmitBO(LendOrder lendOrder, LendOrderExt lendOrderExt);

    /**
     * 转换渠道扩展参数
     *
     * @param extInfo 渠道扩展参数字符串
     * @return 渠道扩展参数
     */
    @Named("mapLendExtendInfo")
    default LendExtendInfo mapLendExtendInfo(String extInfo) {
        if (StringUtils.isBlank(extInfo)) {
            return null;
        }
        return JSON.parseObject(extInfo, LendExtendInfo.class);
    }

    /**
     * lendRecord 转换 lendOrderExt
     *
     * @param lendOrderExt lendOrderExt
     * @param lendRecord   lendRecord
     */
    @InheritConfiguration(name = "lendRecordToLendOrderExt")
    void updateLendOrderExt(@MappingTarget LendOrderExt lendOrderExt, LendRecord lendRecord);

    /**
     * 审核状态装换
     *
     * @param auditStatus 审核状态
     * @return 审核状态枚举
     */
    @Named("mapAuditStatus")
    default AuditStatus mapAuditStatus(String auditStatus) {
        if (StringUtils.isBlank(auditStatus)) {
            return null;
        }
        switch (auditStatus) {
            case "auditing":
                return AuditStatus.auditing;
            case "audited":
                return AuditStatus.audited;
            case "rejected":
                return AuditStatus.rejected;
            default:
        }
        return null;
    }

    /**
     * 转换借款扩展信息
     *
     * @param lendInfo 借款信息
     * @return String
     */
    @Named("mapLendOrderExt")
    default String mapLendOrderExt(String lendInfo) {
        if (StringUtils.isNotBlank(lendInfo)) {
            final LendSubmitBO lendSubmitBO = JSON.parseObject(lendInfo, LendSubmitBO.class);
            final LendExtendInfo extendInfo = lendSubmitBO.getExtendInfo();
            if (extendInfo != null) {
                return JSON.toJSONString(extendInfo);
            }
        }
        return null;
    }

    /**
     * loanStatus 转换为 string
     * INIT("初始化"),
     * FAIL("处理失败"),
     * PROCESSING("处理中"),
     * SUCCESS("处理成功");
     *
     * @param loanStatus 借款状态
     * @return String
     */
    default String mapLendExtStatus(LendStatus loanStatus) {
        if (loanStatus != null) {
            switch (loanStatus) {
                case INIT:
                    return "INIT";
                case PRE_PROCESSING:
                case PROCESSING:
                    return "PROCESSING";
                case SUBMIT_FAIL:
                case FAILED:
                    return "FAIL";
                case SUBMIT_SUCCESS:
                case SUCCESS:
                    return "SUCCESS";
                default:
                    return null;
            }
        }
        return null;
    }

    /**
     * 转换借款状态
     *
     * @param loanStatus 借款状态
     * @return 借款状态枚举
     */
    @Named("mapLendRecordStatus")
    default LendStatus mapLendRecordStatus(String loanStatus) {
        if (StringUtils.isBlank(loanStatus)) {
            return null;
        }
        switch (loanStatus) {
            case "CREATED":
                return LendStatus.INIT;
            case "PROCESSING":
                return LendStatus.PROCESSING;
            case "SUBMIT_FAIL":
                return LendStatus.SUBMIT_FAIL;
            case "LEND_FAIL":
                return LendStatus.FAILED;
            case "LEND_SUCCESS":
            case "PAY_OFF":
                return LendStatus.SUCCESS;
            default:
        }
        return null;
    }

    /**
     * auditStatus 转换为 string
     * audited("审核通过"),
     * rejected("审核拒绝"),
     *
     * @param auditStatus 借款审核状态
     * @return String
     */
    default String mapLendAuditStatus(AuditStatus auditStatus) {
        if (auditStatus != null) {
            return auditStatus.name();
        }
        return null;
    }


    /**
     * loanStatus 转换为 string
     * CREATED("借款提交"),
     * SUBMIT_FAIL("提交失败"),
     * PROCESSING("处理中"),
     * LEND_SUCCESS("借款成功"),
     * LEND_FAIL("借款失败"),
     * PAY_OFF("已还清"),
     * EXCEED("逾期"),
     *
     * @param loanStatus 借款状态
     * @return String
     */
    default String mapLendStatus(LendStatus loanStatus) {
        if (loanStatus != null) {
            switch (loanStatus) {
                case INIT:
                    return "CREATED";
                case PRE_PROCESSING:
                case PROCESSING:
                case SUBMIT_SUCCESS:
                    return "PROCESSING";
                case SUBMIT_FAIL:
                    return "SUBMIT_FAIL";
                case SUCCESS:
                    return "LEND_SUCCESS";
                case FAILED:
                    return "LEND_FAIL";
                default:
                    return null;
            }
        }
        return null;
    }
}