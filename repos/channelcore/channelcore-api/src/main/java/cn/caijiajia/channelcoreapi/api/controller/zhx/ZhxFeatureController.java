package cn.caijiajia.channelcoreapi.api.controller.zhx;

import cn.caijiajia.channelcoreapi.api.controller.zhx.bean.GuaranteeFeatureResp;
import cn.caijiajia.channelcoreapi.constants.feature.FeatureKey;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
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
 * 中禾信特征相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/23
 */
@Api(value = "中禾信特征相关接口")
@RestController
public class ZhxFeatureController {

    @Autowired
    private LendRecordService lendRecordService;

    /**
     * 用户在渠道最近一次借款成功时间
     * 渠道不传时默认全部融担渠道
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 最近一次借款成功时间
     */
    @ApiOperation(value = "用户在渠道最近一次借款成功时间")
    @RequestMapping(value = "/guarantee/feature/lastLentTime", method = RequestMethod.GET)
    public GuaranteeFeatureResp lastLentTime(@RequestParam(value = "uid") String uid, @RequestParam(value = "channel", required = false) String channel) {
        ValidateUtil.checkArgument(StringUtils.isNotBlank(uid), "uid is null");
        final LendRecord lendRecord = lendRecordService.queryLastByChannelAndUid(channel, uid);
        String lastLentTime = Optional.ofNullable(lendRecord)
                .map(LendRecord::getLentTime)
                .map(it -> DateUtil.format(it, "yyyy-MM-dd HH:mm:ss"))
                .orElse(StringUtils.EMPTY);
        Map<String, Object> result = Maps.newHashMap();
        result.put(FeatureKey.LAST_LENT_TIME.getKey(), lastLentTime);
        return new GuaranteeFeatureResp().setResult(result);
    }

}
