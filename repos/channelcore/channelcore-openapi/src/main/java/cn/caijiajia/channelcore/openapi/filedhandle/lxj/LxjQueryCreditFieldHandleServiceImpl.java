package cn.caijiajia.channelcore.openapi.filedhandle.lxj;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.QueryCreditFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.constant.lxj.LxjReasonCode;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * <pre>
 * 乐享借授信结果查询字段映射
 * </pre>
 */
@Service
public class LxjQueryCreditFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.QUERY_CREDIT.name();
    }

    @Override
    public String channel() {
        return SystemConstant.LXJ_ROUTENAME;
    }

    /**
     * 授信拒绝时间映射
     * @param handleVo handleVo
     * @return String
     */
    public String creditFailTimeConvert(QueryCreditFieldHandleVo handleVo) {
        String result = handleVo.getResult();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
            return null;
        }
        if(Objects.nonNull(handleVo.getApprovalTime())){
            return DateUtil.convert2Str(new Date(handleVo.getApprovalTime()), DateUtil.STANDARD_DATE_TIME_FORMAT);
        }
        return null;
    }

    /**
     * 授信成功时间映射
     * @param handleVo handleVo
     * @return String
     */
    public String creditSuccessTimeConvert(QueryCreditFieldHandleVo handleVo) {
        String result = handleVo.getResult();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result) && Objects.nonNull(handleVo.getApprovalTime())) {
            return DateUtil.convert2Str(new Date(handleVo.getApprovalTime()), DateUtil.STANDARD_DATE_TIME_FORMAT);
        }
        return null;
    }


    public String reasonCodeConvert(QueryCreditFieldHandleVo handleVo) {
        String result = handleVo.getResult();
        if (RespChannelCoreCode.STATUS_F.getCode().equals(result)) {
            return LxjReasonCode.OTHER.getCode();
        }
        return null;
    }
}
