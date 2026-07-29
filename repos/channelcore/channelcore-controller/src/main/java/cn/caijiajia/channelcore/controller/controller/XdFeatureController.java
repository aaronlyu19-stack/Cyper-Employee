package cn.caijiajia.channelcore.controller.controller;

import cn.caijiajia.channelcore.components.constants.FeatureKey;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.user.UserDbService;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.resp.XdFeatureResp;
import cn.caijiajia.channelcore.utils.Checker;
import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

/**
 * <pre>
 * 小贷特征相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/23
 */
@Api(value = "小贷特征相关接口")
@RestController
public class XdFeatureController {

    @Autowired
    private UserDbService userDbService;
    @Autowired
    private LendDbService lendDbService;

    /**
     * 用户在渠道的uid
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 渠道的uid
     */
    @ApiOperation(value = "用户在渠道的uid")
    @RequestMapping(value = "/feature/channel/uid", method = RequestMethod.GET)
    public XdFeatureResp getChannelUid(@RequestParam(value = "uid") String uid, @RequestParam(value = "channel") String channel) {
        Checker.checkFalseThrowClientException(StringUtils.isBlank(uid), ChannelBusinessErrorEnum.PARAM_ERROR, "用户Id不能为空");
        Checker.checkFalseThrowClientException(StringUtils.isBlank(channel), ChannelBusinessErrorEnum.PARAM_ERROR, "渠道不能为空");
        final UserInfo userInfo = userDbService.queryUserInfo(channel, null, uid);
        String cuid = Optional.ofNullable(userInfo)
                .map(UserInfo::getCuid)
                .orElse(StringUtils.EMPTY);
        Map<String, Object> result = Maps.newHashMap();
        result.put(FeatureKey.CHANNEL_UID.getKey(), cuid);
        return new XdFeatureResp().setResult(result);
    }

    /**
     * 用户在渠道的订单号
     *
     * @param orderNo 订单号
     * @param channel 渠道
     * @return 渠道的订单号
     */
    @ApiOperation(value = "用户在渠道的订单号")
    @RequestMapping(value = "/feature/channel/orderNo", method = RequestMethod.GET)
    public XdFeatureResp getChannelOrderNo(@RequestParam(value = "orderNo") String orderNo, @RequestParam(value = "channel") String channel) {
        Checker.checkFalseThrowClientException(StringUtils.isBlank(orderNo), ChannelBusinessErrorEnum.PARAM_ERROR, "订单号不能为空");
        Checker.checkFalseThrowClientException(StringUtils.isBlank(channel), ChannelBusinessErrorEnum.PARAM_ERROR, "渠道不能为空");
        final LendOrder lendOrder = lendDbService.findOneByChannelAndOrderNo(channel, orderNo);
        String channelOrderNo = Optional.ofNullable(lendOrder)
                .map(LendOrder::getChannelOrderNo)
                .orElse(StringUtils.EMPTY);
        Map<String, Object> result = Maps.newHashMap();
        result.put(FeatureKey.CHANNEL_ORDER_NO.getKey(), channelOrderNo);
        return new XdFeatureResp().setResult(result);
    }
}
