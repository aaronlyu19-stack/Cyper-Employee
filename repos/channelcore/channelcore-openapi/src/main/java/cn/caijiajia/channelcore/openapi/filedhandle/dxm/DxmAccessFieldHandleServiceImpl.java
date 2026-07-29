package cn.caijiajia.channelcore.openapi.filedhandle.dxm;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.AccessFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmAccessStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmRejectCode;
import cn.caijiajia.channelcore.openapi.constant.xykd.AccessStatus;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.StrategyRefused;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 小赢快贷撞库字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class DxmAccessFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.ACCESS.name();
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }


    public String splitMd5(AccessFieldHandleVo contractFieldHandleVo){
        if(StringUtils.isBlank(contractFieldHandleVo.getSplitString())){
            return null;
        }
        return contractFieldHandleVo.getSplitString()
                .split("-")[contractFieldHandleVo.getSplitIndex()];
    }


    /**
     * 是否可以进行授信申请映射
     * 1-通过，2-拒绝
     * @param contractFieldHandleVo
     * @return
     */
    public String canLoanConvert(AccessFieldHandleVo contractFieldHandleVo) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(contractFieldHandleVo.getResult())) {
            return DxmAccessStatus.ALLOW.getCode();
        }
        return DxmAccessStatus.REJECT.getCode();
    }

    /**
     * 拒绝码
     * @param contractFieldHandleVo
     * @return
     */
    public String reasonCodeConvert(AccessFieldHandleVo contractFieldHandleVo) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(contractFieldHandleVo.getResult())) {
            return null;
        }
        return DxmRejectCode.R0017.getCode();
    }

    /**
     * 拒绝原因
     * @param contractFieldHandleVo
     * @return
     */
    public String reasonMsgConvert(AccessFieldHandleVo contractFieldHandleVo) {
        if (RespChannelCoreCode.STATUS_S.getCode().equals(contractFieldHandleVo.getResult())) {
            return DxmAccessStatus.ALLOW.getMsg();
        }
        if (StringUtils.isBlank(contractFieldHandleVo.getReasonMsg())) {
            return DxmAccessStatus.REJECT.getMsg();
        }
        StrategyRefused strategyRefused = StrategyRefused.valueFrom(contractFieldHandleVo.getReasonMsg());
        return Optional.ofNullable(strategyRefused).map(StrategyRefused::getRefusedMsg).orElse(AccessStatus.REJECT.getMsg());
    }

    /**
     * 根据合同字段处理结果判断是否允许访问，并返回相应的过期时间。
     * 如果处理结果表示允许访问，则直接返回允许访问的标识；
     * 否则，根据渠道配置计算访问拒绝的过期时间，并返回该时间。
     *
     * @param accessFieldHandleVo 处理信息。
     * @return 如果允许访问，则返回允许访问的标识；否则返回访问拒绝的过期时间。
     */
    public String accessExpireTime(AccessFieldHandleVo accessFieldHandleVo) {

        // 获取渠道配置，特别是访问拒绝的天数
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.DXM_ROUTENAME);
        AccessConfig accessConfig = channelConfig.getAccessConfig();

        if (RespChannelCoreCode.STATUS_S.getCode().equals(accessFieldHandleVo.getResult())) {
            Integer checkAccessSuccessHours = accessConfig.getCheckAccessSuccessHours();
            if(Objects.nonNull(checkAccessSuccessHours) && checkAccessSuccessHours > 0 ){
                return DateUtil.convert2Str(new DateTime(new Date()).plusHours(checkAccessSuccessHours).toDate(),DateUtil.STANDARD_DATE_TIME_FORMAT);
            }else {
                return null;
            }
        }
        Integer checkAccessRejectDays = accessConfig.getCheckAccessRejectDays();
        // 计算访问拒绝的过期时间，并返回该时间的字符串表示
        return DateUtil.convert2Str(new DateTime(new Date()).plusDays(checkAccessRejectDays).toDate(),DateUtil.STANDARD_DATE_TIME_FORMAT);
    }


}
