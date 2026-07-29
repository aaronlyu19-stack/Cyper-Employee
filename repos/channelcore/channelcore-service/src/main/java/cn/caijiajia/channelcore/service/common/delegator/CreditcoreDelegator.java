package cn.caijiajia.channelcore.service.common.delegator;

import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.service.bo.credit.DataCollectBo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * Creditcore Delegator
 *
 * @author wuxiaoxing
 * @date 2024/10/24 10:59
 */
@Slf4j
@Service
public class CreditcoreDelegator {

    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;

    @Resource
    private ConfigsUtil configsUtil;

    @Autowired
    private LendTrackingService lendTrackingService;

    /**
     * 收集用户地理位置信息并推送至资信
     *
     * @param uid               用户ID，用于标识用户
     * @param channel           渠道，用于区分数据来源
     * @param address           详细地址，用户的地理位置信息
     * @param province          省份，用户所在省份
     * @param city              城市，用户所在城市
     * @param countryTown       区县，用户所在区县
     * @param userApplyInfo     用户申请信息，用于存储用户相关信息
     * @param creditCoreTokenId 信用平台令牌ID，用于信用数据平台的身份验证
     */
    public void dataCollect(String uid, String channel, String address, String province, String city, String countryTown,
                            Map<String, Object> userApplyInfo, String creditCoreTokenId) {

        DataCollectBo dataCollectBo = new DataCollectBo().setUid(uid).setChannel(channel).setAddress(address)
                .setProvince(province).setCity(city).setCountryTown(countryTown)
                .setUserApplyInfo(userApplyInfo).setCreditCoreTokenId(creditCoreTokenId);

        //执行并埋点
        lendTrackingService.tracking(dataCollectBo, this::handle,LendBizActionCode.TRADE_APILEND_LEND_LBS,
                uid,channel,null);
    }

    private void handle(DataCollectBo dataCollectBo) {
        String uid = dataCollectBo.getUid();
        String channel = dataCollectBo.getChannel();
        String address = dataCollectBo.getAddress();
        String province = dataCollectBo.getProvince();
        String city = dataCollectBo.getCity();
        String countryTown = dataCollectBo.getCountryTown();
        Map<String, Object> userApplyInfo = dataCollectBo.getUserApplyInfo();
        String creditCoreTokenId = dataCollectBo.getCreditCoreTokenId();
        // 创建信用数据收集请求对象
        CreditDataCollectReq infoReq = new CreditDataCollectReq();
        // 设置用户ID
        infoReq.setUid(uid);
        // 设置信用数据名称为LBS_GEO，表示地理位置信息
        infoReq.setCreditName("LBS_GEO");
        // 设置令牌ID
        infoReq.setTokenId(creditCoreTokenId);

        // 创建参数JSON对象，用于存储地理位置信息
        JSONObject param = new JSONObject();
        param.put("countryTown", countryTown);
        param.put("city", city);
        param.put("province", province);
        param.put("address", address);
        // 将参数设置到请求对象中
        infoReq.setParam(param);

        // 记录推送资信数据的日志
        log.info("推送资信数据:{} {} {}", uid, channel, JSON.toJSON(infoReq));

        // 调用信用数据平台的服务进行数据收集
        CreditDataCollectResp infoResp = creditcoreFeignClient.dataCollect(infoReq);
        // 记录推送资信数据返回结果的日志
        log.info("定位信息推送资信数据返回:{} {} {}", uid, channel, JSON.toJSON(infoResp));

        // 检查返回结果，如果返回结果为空或收集状态不是成功
        if (null == infoResp || infoResp.getCollectStatus() != CreditCollectStatusEnum.SUCCESS) {
            // 判断是否忽略数据收集错误
            boolean dataCollectErrorIgnore = configsUtil.commonInGray(CommonGraySwitch.DATA_COLLECT_ERROR_IGNORE, channel, uid);
            if (BooleanUtils.isTrue(dataCollectErrorIgnore)) {
                // 如果忽略错误，记录警告日志
                log.warn("{} {} 推送资信定位数据出错忽略", uid, channel);
            } else {
                // 如果不忽略错误，记录错误日志并抛出业务异常
                log.error("{} {} 推送资信定位数据出错", uid, channel);
                throw new BizException(String.format("%s %s 推送资信定位数据出错", uid, channel));
            }
        } else {
            // 解析返回的地理位置信息
            JSONObject lbsGetGeo = JSON.parseObject(infoResp.getData().get("LbsGetGeo").toString());
            // 将经度和纬度存入用户申请信息中
            // 经度
            userApplyInfo.put("meridian", lbsGetGeo.getString("meridian"));
            // 纬度
            userApplyInfo.put("parallel", lbsGetGeo.getString("parallel"));
        }
    }
}
