package cn.caijiajia.channelcore.openapi.filedhandle.ksqb;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.constant.ksqb.*;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <pre>
 * 小赢快贷授信申请字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class KsqbCreditApplyFieldHandleServiceImpl implements IFieldHandleDifferenceService {
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_APPLY.name();
    }

    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }

    //民族前缀
    private static final String NATION_PREFIX = "NATION_";

    /**
     * 根据传入的处理对象，将其民族字段转换为对应的民族描述。
     *
     * @param handleVo 处理对象，包含需要转换的民族字段。
     * @return 返回转换后的民族描述，如果找不到匹配的民族则返回null。
     */
    public String nationConvert(CreditApplyFieldHandleVo handleVo) {
        for (KsqbNation ksqbNation : KsqbNation.values()) {
            if (ksqbNation.name().equals(NATION_PREFIX + handleVo.getNation())) {
                // 找到匹配的民族，返回其描述
                return ksqbNation.getDesc();
            }
        }
        //默认返回
        return null;
    }

    /**
     * 人脸识别运营商
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String faceProviderConvert(CreditApplyFieldHandleVo handleVo) {
        if (StringUtils.isNotBlank(handleVo.getSupplier())) {
            // 找到匹配，返回其描述
            return KsqbFaceProvider.valueOf(handleVo.getSupplier()).getDesc();
        }
        //默认返回
        return null;
    }

    /**
     * 月收入
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String monthlyIncomeConvert(CreditApplyFieldHandleVo handleVo) {
        if (StringUtils.isNotBlank(handleVo.getMonthlyIncome())) {
            // 找到匹配，返回其描述
            return KsqbMonthIncomeRange.valueOf(handleVo.getMonthlyIncome()).getDesc();
        }
        //默认返回
        return null;
    }


    /**
     * 婚姻
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String marriageConvert(CreditApplyFieldHandleVo handleVo) {
        if (StringUtils.isNotBlank(handleVo.getMarriage())) {
            // 找到匹配，返回其描述
            return KsqbMaritalStatus.valueOf(handleVo.getMarriage()).getApplyMarriageEnum().name();
        }
        //默认返回
        return null;
    }

    /**
     * 职业类型转换
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String workTypeConvert(CreditApplyFieldHandleVo handleVo) {
        if (StringUtils.isNotBlank(handleVo.getWorkType())) {
            // 找到匹配，返回其描述
            return KsqbOccupation.valueOf(handleVo.getWorkType()).getDesc();
        }
        //默认返回
        return null;
    }

    /**
     * 学历
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String educationConvert(CreditApplyFieldHandleVo handleVo) {
        if (StringUtils.isNotBlank(handleVo.getEducation())) {
            // 找到匹配，返回其描述
            return KsqbDegree.valueOf(handleVo.getEducation()).getEducationEnum().name();
        }
        //默认返回
        return null;
    }

    /**
     * 从身份证ocr中获取身份证有效期
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String validDateConvert(CreditApplyFieldHandleVo handleVo) {
        if (StringUtils.isNotBlank(handleVo.getStartDate()) && StringUtils.isNotBlank(handleVo.getEndDate())) {
            //日期转换返回
            return DateUtil.convert2Str(DateUtil.convert2Date(handleVo.getStartDate(), DateUtil.STANDARD_DATE_FORMAT), DateUtil.THIRD_DATE_FORMAT)
                    + " - " +
                    (handleVo.getEndDate().contains(DateUtil.LONG_TERM_DESC) ?
                            DateUtil.LONG_TERM_FORMAT_VALUE :
                            DateUtil.convert2Str(DateUtil.convert2Date(handleVo.getEndDate(), DateUtil.STANDARD_DATE_FORMAT), DateUtil.THIRD_DATE_FORMAT));
        }
        //默认返回
        return null;
    }

    /**
     * 身份证有效期开始
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String startDateConvert(CreditApplyFieldHandleVo handleVo) {
        if (StringUtils.isNotBlank(handleVo.getStartDate())) {
            //日期转换返回
            return DateUtil.convert2Str(DateUtil.convert2Date(handleVo.getStartDate(), DateUtil.STANDARD_DATE_FORMAT), DateUtil.THIRD_DATE_FORMAT);
        }
        //默认返回
        return null;
    }

    /**
     * 身份证有效期结束
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String endDateConvert(CreditApplyFieldHandleVo handleVo) {
        if (StringUtils.isNotBlank(handleVo.getEndDate())) {
            //日期转换返回
            return handleVo.getEndDate().contains(DateUtil.LONG_TERM_DESC) ?
                    DateUtil.LONG_TERM_FORMAT_VALUE :
                    DateUtil.convert2Str(DateUtil.convert2Date(handleVo.getEndDate(), DateUtil.STANDARD_DATE_FORMAT), DateUtil.THIRD_DATE_FORMAT);
        }
        //默认返回
        return null;
    }


    /**
     * 是否可以重新申请
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public Boolean canReapply(CreditApplyFieldHandleVo handleVo) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(handleVo.getResult())) {
            Date approvalDate = new Date(handleVo.getApprovalTime());
            int diffDays = DateUtil.getDiffDays(approvalDate, new Date());
            if (diffDays > 30) {
                List<LendOrder> lendOrderList = lendOrderWrapMapper.queryLentOrdersByUidAndChannel(handleVo.getUid(), channel());
                if (CollectionUtils.isEmpty(lendOrderList)) {
                    // 授信通过且30天内没有成功动支
                    return true;
                }
            }
        }
        if (RespChannelCoreCode.STATUS_F.getCode().equals(handleVo.getResult())) {
            Date applyDate = new Date(handleVo.getApplyTime());
            int diffDays = DateUtil.getDiffDays(applyDate, new Date());
            if (diffDays > 30) {
                // 授信失败超过30天
                return diffDays > 30;
            }
        }

        //默认返回
        return false;
    }

    /**
     * 账户解冻时间
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public Long unfrozenTime(CreditApplyFieldHandleVo handleVo) {
        long blockExpireTime = 0L;
        // 获取管制码
        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(handleVo.getUid(), null, null);
        if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
            List<BlockCodeQueryResp> noExpireDate = blockCodeQueryResps.stream().filter(blockCodeQueryResp -> Objects.isNull(blockCodeQueryResp.getExpireDate())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(noExpireDate)) {
                // 管制码没有有效期，长期冻结
                return DateUtil.defaultValidTime();
            }
            // 获取多大管制到期时间
            blockExpireTime = blockCodeQueryResps.stream()
                    .filter(blockCodeQueryResp -> Objects.nonNull(blockCodeQueryResp.getExpireDate()))
                    .mapToLong(blockCodeQueryResp -> blockCodeQueryResp.getExpireDate().getTime())
                    .max().orElse(0);

        }
        // 管制到期时间
        return blockExpireTime > 0 ? blockExpireTime : null;
    }

    /**
     * 额度失效时间
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public Long expireTime(CreditApplyFieldHandleVo handleVo) {
        long accountExpireTime = 0L;
        long blockTime = 0L;
        // 获取管制码
        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(handleVo.getUid(), null, null);
        if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
            // 获取最小管制开始时间
            blockTime = blockCodeQueryResps.stream()
                    .filter(blockCodeQueryResp -> Objects.nonNull(blockCodeQueryResp.getUpdatedAt()))
                    .mapToLong(blockCodeQueryResp -> blockCodeQueryResp.getUpdatedAt().getTime())
                    .min().orElse(0);

        }

        if (StringUtils.isNotBlank(handleVo.getExpireDate())) {
            //账户到期时间
            accountExpireTime = DateUtil.convert2Date(handleVo.getExpireDate(), DateUtil.STANDARD_DATE_FORMAT).getTime();
        }

        if (Objects.nonNull(handleVo.getExpiryTime())) {
            //账户到期时间
            accountExpireTime = handleVo.getExpiryTime().getTime();
        }

        // 去最小时间
        return Math.min(blockTime, accountExpireTime);
    }


    /**
     * 根据账户状态确定信用状态。
     *
     * @param handleVo 信用申请处理对象，包含账户状态等信息。
     * @return 返回信用合同的状态，可能的返回值包括"ACTIVE"（活跃）、"EXPIRED"（过期）和"FROZEN"（冻结）。
     */
    public String creditStatus(CreditApplyFieldHandleVo handleVo) {
        // 判断账户状态为活跃
        if ("ACTIVE".equals(handleVo.getAccountStatus())) {
            // 查询管制码列表以判断是否冻结
            List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(handleVo.getUid(), null, null);
            // 如果存在管制码，表示账户被冻结
            if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
                return KsqbCreditContractState.FROZEN.name();
            }
            // 无管制码，账户为活跃状态
            return KsqbCreditContractState.ACTIVE.name();
        } else if ("INACTIVE".equals(handleVo.getAccountStatus())) {
            // 账户状态为非活跃（过期）
            return KsqbCreditContractState.EXPIRED.name();
        } else if ("FROZEN".equals(handleVo.getAccountStatus())) {
            // 账户状态为冻结
            return KsqbCreditContractState.FROZEN.name();
        }
        return null;
    }
}
