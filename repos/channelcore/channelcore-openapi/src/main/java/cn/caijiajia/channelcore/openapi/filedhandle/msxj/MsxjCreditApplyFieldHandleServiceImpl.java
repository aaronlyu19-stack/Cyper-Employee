package cn.caijiajia.channelcore.openapi.filedhandle.msxj;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.msxj.MsxjEducation;
import cn.caijiajia.channelcore.openapi.constant.msxj.MsxjWorkType;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 马上消金授信申请字段映射
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class MsxjCreditApplyFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_APPLY.name();
    }

    @Override
    public String channel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }




    /**
     * 工作类型转换
     *
     * @param handleVo 处理对象
     * @return 返回转换后的描述
     */
    public ApplyEducationEnum educationConvert(CreditApplyFieldHandleVo handleVo) {
        for (MsxjEducation msxjEducation : MsxjEducation.values()) {
            if (msxjEducation.getCode().equals(handleVo.getEducation())) {
                // 找到匹配，返回其描述
                return msxjEducation.getApplyEducation();
            }
        }
        //默认返回
        return null;
    }

    /**
     * 工作类型转换
     *
     * @param handleVo 处理对象
     * @return 返回转换后的描述
     */
    public String workTypeConvert(CreditApplyFieldHandleVo handleVo) {
        for (MsxjWorkType msxjWorkType : MsxjWorkType.values()) {
            if (msxjWorkType.getCode().equals(handleVo.getWorkType())) {
                // 找到匹配，返回其描述
                return msxjWorkType.getMsg();
            }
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
        if (StringUtils.isNotBlank(handleVo.getValidDate())) {
            String[] split = handleVo.getValidDate().split("-");
            if (split.length >= 2) {
                //日期转换返回
                return DateUtil.convert2Str(DateUtil.conver2Date(split[0]), DateUtil.THIRD_DATE_FORMAT)
                        + " - " +
                        (split[1].contains(DateUtil.LONG_TERM_DESC) ?
                                DateUtil.LONG_TERM_FORMAT_VALUE :
                                DateUtil.convert2Str(DateUtil.conver2Date(split[1]), DateUtil.THIRD_DATE_FORMAT));
            }
        }
        //默认返回
        return null;
    }

    /**
     * 将有效的日期字符串转换为指定格式的日期字符串。
     * <p>
     * 此方法用于处理信用申请字段处理VO中的有效日期字段，尝试将日期字符串从"年-月-日"的格式转换为指定的日期格式。
     * 如果输入的日期字符串格式正确且不为空，则进行转换；否则，返回null。
     *
     * @param handleVo 信用申请字段处理VO对象，其中包含需要转换的有效日期字段。
     * @return 转换后的日期字符串，如果输入日期无效或为空，则返回null。
     */
    public String validDateStartConvert(CreditApplyFieldHandleVo handleVo) {
        // 检查有效日期字段是否为空或包含空白字符
        if (StringUtils.isNotBlank(handleVo.getValidDate())) {
            // 使用"-"字符分割日期字符串
            String[] split = handleVo.getValidDate().split("-");
            // 确保分割后的数组至少包含两个元素（年和月）
            if (split.length >= 2) {
                // 将年的部分转换为日期对象，然后将其转换为指定格式的日期字符串
                // 日期转换返回
                return DateUtil.convert2Str(DateUtil.conver2Date(split[0]), DateUtil.THIRD_DATE_FORMAT);
            }
        }
        // 默认返回
        return null;
    }

    /**
     * 根据有效日期字段处理vo对象，转换为结束日期的字符串格式。
     * <p>
     * 该方法主要用于处理信用申请中的有效日期字段，根据日期的格式化情况返回不同的结束日期字符串。
     * 如果有效日期包含长期的描述，则返回长期的固定字符串表示；否则，将日期转换为指定格式的字符串。
     * </p>
     *
     * @param handleVo 有效日期字段处理vo对象，包含需要处理的有效日期字符串。
     * @return 结束日期的字符串表示，如果有效日期为空或格式不正确，则返回null。
     */
    public String validDateEndConvert(CreditApplyFieldHandleVo handleVo) {
        // 检查有效日期字段是否为空或含有空白字符
        if (StringUtils.isNotBlank(handleVo.getValidDate())) {
            // 使用"-"分割有效日期字符串
            String[] split = handleVo.getValidDate().split("-");
            // 确保分割后的数组至少包含两个元素
            if (split.length >= 2) {
                // 判断第二部分是否包含长期的描述
                // 日期转换返回
                return split[1].contains(DateUtil.LONG_TERM_DESC) ?
                        DateUtil.LONG_TERM_FORMAT_VALUE :
                        DateUtil.convert2Str(DateUtil.conver2Date(split[1]), DateUtil.THIRD_DATE_FORMAT);
            }
        }
        // 默认返回null，表示有效日期字段无法转换为结束日期字符串
        //默认返回
        return null;
    }


}
