package cn.caijiajia.channelcore.openapi.filedhandle.ksqb;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.RepayFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRepayMode;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 还款字段处理
 *
 * @author wuxiaoxing
 * @date 2023/6/13 16:51
 */
@Service
public class KsqbRepayFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.KSQB_REPAY.name();
    }

    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }

    /**
     * 还款分期转换
     *
     * @param handleVo 处理对象，包含需要转换字段。
     * @return 返回转换后描述
     */
    public String periodNosConvert(RepayFieldHandleVo handleVo) {
        if (KsqbRepayMode.ADVANCE_SETTLE.name().equals(handleVo.getRepayMode())) {
            //提前结清
            return "all";
        }
        //返回分期
        return StringUtils.join(handleVo.getRepayStages(), ",");
    }

    /**
     * 计算并返回保证费用的相关信息。
     *
     * @param handleVo 包含保证费用和费用键的处理对象。{@link RepayFieldHandleVo}
     * @return 如果保证费用存在且大于0，则返回包含费用详情的JSON对象列表；否则返回空列表。
     */
    public Object guaranteeFee(RepayFieldHandleVo handleVo) {
        // 当保证费用存在且大于0时，构建并返回费用详情的JSON对象列表
        if (Objects.nonNull(handleVo.getGuaranteeFee()) && handleVo.getGuaranteeFee() > 0) {
            JSONObject jsonObject = new JSONObject();
            // 添加担保费
            jsonObject.put("fee_fen", handleVo.getGuaranteeFee());
            // 添加费用键
            jsonObject.put("fee_key", handleVo.getFeeKey());
            return Lists.newArrayList(jsonObject);
        }
        // 保证费用不存在或为0时，返回空列表
        return Lists.newArrayList();
    }

}
